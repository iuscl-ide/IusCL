/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.text.MessageFormat;

import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IncrementalProjectBuilder;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.IPackageFragment;
import org.eclipse.jdt.core.IType;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.JavaModelException;
import org.eclipse.jdt.core.search.SearchEngine;
import org.eclipse.jdt.ui.JavaUI;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.dialogs.SelectionDialog;
import org.eclipse.ui.ide.IDE;
import org.eclipse.ui.ide.undo.CreateProjectOperation;
import org.eclipse.ui.ide.undo.WorkspaceUndoUtil;
import org.iuscl.classes.IusCLStrings;
import org.iuscl.sysutils.IusCLErrorUtils;
import org.jboss.forge.roaster.Roaster;
import org.jboss.forge.roaster.model.JavaType;
import org.jboss.forge.roaster.model.source.JavaClassSource;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.filter.ContentFilter;
import org.jdom.input.SAXBuilder;
import org.jdom.output.Format;
import org.jdom.output.XMLOutputter;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class IusCLDesignUtils {

	private static final String IUSCLPROJ_FILE = "design-application-settings.iusclproj";

	private final ContentFilter commentContentFilter = new ContentFilter();
	static {
		commentContentFilter.setCommentVisible(true);
	}

	public String getEclipseLineSep() {
		return System.getProperty(Platform.PREF_LINE_SEPARATOR);	
	}
	
	public IusCLDesignApplicationSettings loadDesignApplicationSettings(IProject iProject) {
		IFile iFile = (IFile) iProject.findMember(IUSCLPROJ_FILE);
		if (iFile == null) {
			return null;
		}
		String iFileOSPath = iFile.getLocation().toOSString();
		Document jdomDocument = IusCLDesignUtils.loadJdomDocumentFromFile(iFileOSPath);
		if (jdomDocument == null) {
			return null;
		}
		Element jdomRootElement = jdomDocument.getRootElement();
		String applicationVersion = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_VERSION);
		String applicationTitle = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_TITLE);
		String applicationTitleDeclarationClass = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_TITLE_DECLARATION_CLASS);
		String applicationMainIcon = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_MAIN_ICON);
		String applicationMainIconDeclarationClass = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_MAIN_ICON_DECLARATION_CLASS);
		String autoCreateFormsDeclarationClass = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.AUTO_CREATE_FORMS_DECLARATION_CLASS);
		String applicationResourcesFolderRelativePath = loadJdomElementValue(jdomRootElement, IusCLDesignApplicationSettings.APPLICATION_RESOURCES_FOLDER_RELATIVE_PATH);
		return new IusCLDesignApplicationSettings(applicationVersion, applicationTitle, applicationTitleDeclarationClass, applicationMainIcon,
				applicationMainIconDeclarationClass, autoCreateFormsDeclarationClass, applicationResourcesFolderRelativePath);
	}

	public void saveDesignApplicationJdomElementValue(IProject iProject, String elementName, String elementValue) {
		IFile iFile = (IFile) iProject.findMember(IUSCLPROJ_FILE);
		if (iFile == null) {
			return;
		}
		String iFileOSPath = iFile.getLocation().toOSString();
		Document jdomDocument = IusCLDesignUtils.loadJdomDocumentFromFile(iFileOSPath);
		if (jdomDocument == null) {
			return;
		}
		Element jdomRootElement = jdomDocument.getRootElement();
		Element applicationTitleElement = jdomRootElement.getChild(elementName);
		if (applicationTitleElement != null) {
			applicationTitleElement.setText(elementValue);
		} else {
			applicationTitleElement = new Element(elementName);
			applicationTitleElement.setText(elementValue);
			jdomRootElement.addContent(applicationTitleElement);
		}
		IusCLDesignUtils.saveJdomDocument(jdomDocument, iFileOSPath);
	}

	private String loadJdomElementValue(Element jdomRootElement, String elementName) {
		Element element = jdomRootElement.getChild(elementName);
		if (element != null) {
			return element.getText();
		}
		return null;
	}

	public Document loadJdomDocumentFromFile(String fileOSPath) {
		SAXBuilder jdomBuilder = new SAXBuilder();
		Document jdomDocument = null;
		try {
			jdomDocument = jdomBuilder.build(new FileReader(fileOSPath));
		} catch (Exception exception) {
			String exceptionMessage = MessageFormat.format("{0}: \"{1}\" on load jdom document from file", exception.getClass().getSimpleName(),
					exception.getMessage());
			log.error(exceptionMessage, exception);
			IusCLErrorUtils.showErrorDialog(exceptionMessage, exception);
		}
		return jdomDocument;
	}

	public Document loadJdomDocumentFromString(String xmlContent) {
		SAXBuilder jdomBuilder = new SAXBuilder();
		Document jdomDocument = null;
		try {
			jdomDocument = jdomBuilder.build(new StringReader(xmlContent));
		} catch (Exception exception) {
			String exceptionMessage = MessageFormat.format("{0}: \"{1}\" on load jdom document from string", exception.getClass().getSimpleName(),
					exception.getMessage());
			log.error(exceptionMessage, exception);
			IusCLErrorUtils.showErrorDialog(exceptionMessage, exception);
		}
		return jdomDocument;
	}

	public void saveJdomDocument(Document jdomDocument, String fileOSPath) {
		saveJdomDocument(jdomDocument, fileOSPath, "\t", "\n");
	}

	public void saveJdomDocument(Document jdomDocument, String fileOSPath, String indent, String lineSeparator) {
		Format jdomSerializeFormat = Format.getPrettyFormat();
		jdomSerializeFormat.setIndent(indent);
		jdomSerializeFormat.setLineSeparator(lineSeparator);
		XMLOutputter xmlOutputter = new XMLOutputter(jdomSerializeFormat);
		try (FileOutputStream fileOutputStream = new FileOutputStream(fileOSPath)) {
			xmlOutputter.output(jdomDocument, fileOutputStream);
		} catch (IOException ioException) {
			String exceptionMessage = MessageFormat.format("IOException: \"{0}\" on save jdom document", ioException.getMessage());
			log.error(exceptionMessage, ioException);
			IusCLErrorUtils.showErrorDialog(exceptionMessage, ioException);
		}
	}

	public JavaClassSource loadJavaClassSourceFromFile(String classFileOSPath) {
		try {
			JavaType<?> classJavaType = Roaster.parse(new File(classFileOSPath));
			if (classJavaType == null) {
				return null;
			}
			return (JavaClassSource) classJavaType;
		} catch (IOException ioException) {
			String exceptionMessage = MessageFormat.format("IOException: \"{0}\" on load Java class source", ioException.getMessage());
			log.error(exceptionMessage, ioException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, ioException);
		}
		return null;
	}

	public JavaClassSource loadJavaClassSourceFromContent(String javaClassContent) {
		JavaType<?> classJavaType = Roaster.parse(javaClassContent);
		if (classJavaType == null) {
			return null;
		}
		return (JavaClassSource) classJavaType;
	}

	public String findJavaClassOSPathInProject(IProject iProject, String javaClassCanonicalName) {
		IType iType = findJavaClassITypeInProject(iProject, javaClassCanonicalName);
		if (iType == null) {
			return null;
		}
		return iType.getResource().getLocation().toOSString();
	}

	public IType findJavaClassITypeInProject(IProject iProject, String javaClassCanonicalName) {
		IJavaProject iJavaProject = JavaCore.create(iProject);
		try {
			return iJavaProject.findType(javaClassCanonicalName);
		} catch (JavaModelException javaModelException) {
			String exceptionMessage = MessageFormat.format("JavaModelException: \"{0}\" on find Java class source", javaModelException.getMessage());
			log.error(exceptionMessage, javaModelException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, javaModelException);
		}
		return null;
	}

	public IFile findJavaClassIFileInProject(IProject iProject, String javaClassCanonicalName) {
		try {
			return (IFile) IusCLDesignUtils.findJavaClassITypeInProject(iProject, javaClassCanonicalName).getUnderlyingResource();
		} catch (JavaModelException javaModelException) {
			String exceptionMessage = MessageFormat.format("JavaModelException: \"{0}\" on find Java class source", javaModelException.getMessage());
			log.error(exceptionMessage, javaModelException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, javaModelException);
		}
		return null;
	}

	public String loadTextFromTemplate(String templateFileName) {
		IusCLStrings lines = new IusCLStrings();
		lines.loadFromResource(IusCLDesignIDE.class, "/resources/templates/" + templateFileName);
		return lines.getText();
	}

	public String findPackageElementName(IProject iProject, String containerName) {
		IJavaProject iJavaProject = JavaCore.create(iProject);
		IPackageFragment packageFragment;
		try {
			packageFragment = iJavaProject.findPackageFragment(new Path(containerName));
			return packageFragment.getElementName();
		} catch (JavaModelException javaModelException) {
			String exceptionMessage = MessageFormat.format("JavaModelException: \"{0}\" on find Java package element name",
					javaModelException.getMessage());
			log.error(exceptionMessage, javaModelException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, javaModelException);
		}
		return null;
	}

	public String findResOSPathFromProjectRelativePath(IProject iProject, String projectRelativePath) {
		IResource iResource = iProject.findMember(projectRelativePath);
		if (iResource == null) {
			return null;
		}
		return iResource.getLocation().toOSString();
	}

	public String findResProjectRelativePathFromOSPath(IProject iProject, String resourceOSPath) {
		File file = new File(resourceOSPath);
		IFile[] files = iProject.getWorkspace().getRoot().findFilesForLocationURI(file.toURI());
		if (files.length == 0) {
			return null;
		}
		return files[0].getProjectRelativePath().toString();
	}

	public void createProject(IProject iProject, String projectFolderPath, Shell shell) {
		try {
			URI projectLocationURI = (new File(projectFolderPath)).toURI();
			IProjectDescription iProjectDescription = ResourcesPlugin.getWorkspace().newProjectDescription(iProject.getName());
			iProjectDescription.setLocationURI(projectLocationURI);
			final CreateProjectOperation createProjectOperation = new CreateProjectOperation(iProjectDescription, "New Project");
			PlatformUI.getWorkbench().getOperationSupport().getOperationHistory().execute(createProjectOperation, null,
					WorkspaceUndoUtil.getUIInfoAdapter(shell));
		} catch (ExecutionException executionException) {
			String exceptionMessage = MessageFormat.format("ExecutionException: \"{0}\" on create project", executionException.getMessage());
			log.error(exceptionMessage, executionException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, executionException);
		}
	}

	public void refreshProject(IProject iProject) {
		try {
			iProject.refreshLocal(IResource.DEPTH_INFINITE, null);
		} catch (CoreException coreException) {
			String exceptionMessage = MessageFormat.format("coreException: \"{0}\" on project refresh", coreException.getMessage());
			log.error(exceptionMessage, coreException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, coreException);
		}
	}

	public void buildProject(IProject iProject) {
		try {
			iProject.build(IncrementalProjectBuilder.INCREMENTAL_BUILD, null);
		} catch (CoreException coreException) {
			String exceptionMessage = MessageFormat.format("coreException: \"{0}\" on project incremental build", coreException.getMessage());
			log.error(exceptionMessage, coreException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, coreException);
		}
	}

	public IEditorPart openActivateFileEditor(IFile iFile) {
		IWorkbenchPage iWorkbenchPage = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
		try {
			return IDE.openEditor(iWorkbenchPage, iFile, true);
		} catch (CoreException coreException) {
			String exceptionMessage = MessageFormat.format("coreException: \"{0}\" on open and activate file editor", coreException.getMessage());
			log.error(exceptionMessage, coreException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, coreException);
		}
		return null;
	}

	public String showChooseClassDialog(Shell shell, String title, String message) {
		try {
			SelectionDialog typeSelectionDialog = JavaUI.createTypeDialog(shell, PlatformUI.getWorkbench().getProgressService(),
					SearchEngine.createWorkspaceScope(), 256, false);
			typeSelectionDialog.setTitle(title);
			typeSelectionDialog.setMessage(message);
			if (typeSelectionDialog.open() == Window.OK) {
				Object[] results = typeSelectionDialog.getResult();
				if (results != null && results.length > 0) {
					IType selectedIType = (IType) results[0];
					return selectedIType.getFullyQualifiedName();
				}
			}
		} catch (JavaModelException javaModelException) {
			String exceptionMessage = "JavaModelException in choose class dialog";
			log.error(exceptionMessage, javaModelException);
			IusCLDesignErrorUtils.showEclipseErrorDialog(exceptionMessage, javaModelException);
		}
		return null;
	}
}
