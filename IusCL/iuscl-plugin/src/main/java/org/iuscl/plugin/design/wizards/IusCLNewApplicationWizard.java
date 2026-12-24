/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design.wizards;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.iuscl.classes.IusCLStrings;
import org.iuscl.plugin.IusCLPlugin;
import org.iuscl.plugin.design.IusCLDesignApplicationSettings;
import org.iuscl.plugin.design.IusCLDesignRectangle;
import org.iuscl.plugin.design.IusCLDesignUtils;
import org.iuscl.plugin.preferences.IusCLDesignPreferences;
import org.iuscl.sysutils.IusCLFileSearchRec;
import org.iuscl.sysutils.IusCLFileUtils;
import org.iuscl.sysutils.IusCLStrUtils;
import org.jboss.forge.roaster.model.source.JavaClassSource;
import org.jdom.Document;
import org.jdom.Element;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IusCLNewApplicationWizard extends Wizard implements INewWizard {

	private static final String DOT = ".";
	private static final String FORMS = "forms";
	private static final String JAVA = "java";
	private static final String IUSCLFM = "iusclfm";
	private static final String DOT_JAVA = DOT + JAVA;
	private static final String DOT_IUSCLFM = DOT + IUSCLFM;

	private static final String SRC = "src";
	private static final String MAIN = "main";
	private static final String RESOURCES = "resources";
	private static final String ICONS = "icons";
	private static final String LIB = "lib";
	private static final String CLASSES = "classes";
	private static final String TARGET = "target";
	private static final String NAME = "name";
	private static final String IUSCL = "iuscl";

	IusCLNewApplicationWizardPage newApplicationWizardPage;

	public void init(IWorkbench workbench, IStructuredSelection selection) {
		this.setWindowTitle("New IusCL Application");
		this.setDefaultPageImageDescriptor(
				ImageDescriptor.createFromURL(this.getClass().getResource("/resources/images/IusCLApplicationDesignWizardBanner.png")));
	}

	@Override
	public void addPages() {
		newApplicationWizardPage = new IusCLNewApplicationWizardPage();
		addPage(newApplicationWizardPage);
	}

	public boolean performFinish() {
		String projectName = newApplicationWizardPage.getProjectName();
		String formName = newApplicationWizardPage.getFormName();
		String packageName = newApplicationWizardPage.getPackageName();
		String projectFolderPath = newApplicationWizardPage.getProjectPath();
		
		/* Delete application folder if already exists */
		if (IusCLFileUtils.folderExists(projectFolderPath)) {
			IusCLFileUtils.deleteFolderIncludingName(projectFolderPath);
		}
		
		/* Project */
		IProject iProject = ResourcesPlugin.getWorkspace().getRoot().getProject(projectName);

		/* Create the generic project in workspace */
		IusCLDesignUtils.createProject(iProject, projectFolderPath, getShell());

		/* Application project */
		String projectContents = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewProject_project__xml.template");
		Document projectJdomDocument = IusCLDesignUtils.loadJdomDocumentFromString(projectContents);
		Element projectJdomRootElement = projectJdomDocument.getRootElement();
		projectJdomRootElement.getChild(NAME).setText(projectName);
		IusCLDesignUtils.saveJdomDocument(projectJdomDocument, IusCLFileUtils.createPathName(projectFolderPath, ".project"));

		/* target/classes path */
		IusCLFileUtils.createFolder(IusCLFileUtils.createPathName(projectFolderPath, TARGET, CLASSES));
		/* lib path */
		String libFolder = IusCLFileUtils.createPathName(projectFolderPath, LIB);
		IusCLFileUtils.createFolder(libFolder);

		/* Copy IusCL packages */
		String pluginFolder = IusCLPlugin.getPluginFolder();
		String iusclRuntimePackagesFolder = IusCLFileUtils.createPathName(pluginFolder, "iuscl-runtime-packages");
		IusCLFileUtils.copyFolderIncludingName(iusclRuntimePackagesFolder, libFolder);

		/* Application classpath */
		String classpathContents = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewProject_classpath__xml.template");
		IusCLFileSearchRec fileSearchRec = new IusCLFileSearchRec();
		fileSearchRec.setIncludeNamePattern(".jar");
		IusCLStrings iusclJarList = IusCLFileUtils.findFiles(libFolder, fileSearchRec);
		iusclJarList.sort();
		int libRelativePos = projectFolderPath.length() + 1;
		String ls = IusCLStrUtils.sLineBreak();
		for (int index = 0; index < iusclJarList.size(); index++) {
			String lineFile = iusclJarList.get(index).replace("\\", "/").substring(libRelativePos);
			String libLine = "<classpathentry kind=\"lib\" path=\"" + lineFile + "\"/>" + ls;
			classpathContents = classpathContents.replace("</classpath>", libLine + "</classpath>");
		}
		IusCLStrUtils.saveStringToFile(classpathContents, IusCLFileUtils.createPathName(projectFolderPath, ".classpath"));

		/* Application settings */
		String applicationClassPackage = packageName + DOT + IUSCL;
		String applicationShortClassName = projectName.substring(0, 1).toUpperCase() + projectName.substring(1);
		String applicationCanonicalClassName = applicationClassPackage + DOT + applicationShortClassName;

		String settingsContents = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewProject_iusclproj__xml.template");
		Document settingsJdomDocument = IusCLDesignUtils.loadJdomDocumentFromString(settingsContents);
		Element settingsJdomRootElement = settingsJdomDocument.getRootElement();
		settingsJdomRootElement.getChild(IusCLDesignApplicationSettings.AUTO_CREATE_FORMS_DECLARATION_CLASS).setText(applicationCanonicalClassName);
		settingsJdomRootElement.getChild(IusCLDesignApplicationSettings.APPLICATION_TITLE_DECLARATION_CLASS).setText(applicationCanonicalClassName);
		settingsJdomRootElement.getChild(IusCLDesignApplicationSettings.APPLICATION_MAIN_ICON_DECLARATION_CLASS).setText(applicationCanonicalClassName);
		IusCLDesignUtils.saveJdomDocument(settingsJdomDocument,
				IusCLFileUtils.createPathName(projectFolderPath, "design-application-settings.iusclproj"));

		/* Application path */
		String applicationJavaFolderPath = IusCLFileUtils.createPathName(projectFolderPath, SRC, MAIN, JAVA);
		IusCLFileUtils.createFolder(applicationJavaFolderPath);
		String[] packageFolderNames = packageName.split("\\.");
		for (String packageFolderName : packageFolderNames) {
			applicationJavaFolderPath = IusCLFileUtils.createPathName(applicationJavaFolderPath, packageFolderName);
		}
		applicationJavaFolderPath = IusCLFileUtils.createPathName(applicationJavaFolderPath, IUSCL);
		IusCLFileUtils.createFolder(applicationJavaFolderPath);

		/* Application resources */
		String applicationResFolderPath = IusCLFileUtils.createPathName(projectFolderPath, SRC, MAIN, RESOURCES);
		IusCLFileUtils.createFolder(applicationResFolderPath);
		String iconsResFolderPath = IusCLFileUtils.createPathName(applicationResFolderPath, ICONS);
		IusCLFileUtils.createFolder(iconsResFolderPath);

		/* Application class */
		String applicationJavaFilePath = IusCLFileUtils.createPathName(applicationJavaFolderPath, applicationShortClassName + DOT_JAVA);
		String applicationJavaContent = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewProject_java__java.template");
		JavaClassSource applicationJavaClassSource = IusCLDesignUtils.loadJavaClassSourceFromContent(applicationJavaContent);
		applicationJavaClassSource.setName(applicationShortClassName);
		
		/* Comments / Replacements / Enters */
		String javaContent = applicationJavaClassSource.toUnformattedString();
		javaContent = javaContent.replace("_packageName_", applicationClassPackage);
		javaContent = javaContent.replace("_ApplicationName_", applicationShortClassName);
		javaContent = javaContent.replace("_applicationName_", applicationShortClassName.substring(0, 1).toLowerCase() + applicationShortClassName.substring(1));
		IusCLStrUtils.saveStringToFile(javaContent, applicationJavaFilePath);
		
		/* Application main form path */
		String formsJavaPath = IusCLFileUtils.createPathName(applicationJavaFolderPath, FORMS);
		String formsPackage = applicationClassPackage + DOT + FORMS;
		IusCLFileUtils.createFolder(formsJavaPath);
		
		String formShortClassName = formName.substring(0, 1).toUpperCase() + formName.substring(1);
		String varFormName = formShortClassName.substring(0, 1).toLowerCase() + formName.substring(1);
		IusCLDesignRectangle formDimensions = new IusCLDesignRectangle(IusCLDesignPreferences.getNewFormLeft(),
				IusCLDesignPreferences.getNewFormTop(), IusCLDesignPreferences.getNewFormWidth(),
				IusCLDesignPreferences.getNewFormHeight());

		/* Application main form class + iusclfm */
		IusCLNewWizardUtils.createNewForm(formsJavaPath, formsPackage, formName, varFormName, formDimensions);
		/* Application auto create main form */
		IusCLNewWizardUtils.addAutoCreateForm(applicationJavaFilePath, formsPackage, formShortClassName, varFormName, true);

		/* Refresh project */
		IusCLDesignUtils.refreshProject(iProject);
		/* Build project */
		IusCLDesignUtils.buildProject(iProject);

		/* Open application Java */
		IusCLNewWizardUtils.openJavaFileInIDE(iProject, applicationClassPackage + DOT + applicationShortClassName);
		/* Open main form Java */
		IusCLNewWizardUtils.openJavaFileInIDE(iProject, formsPackage + DOT + formShortClassName);
		/* Open main form FM */
		IFile iFileJava = IusCLDesignUtils.findJavaClassIFileInProject(iProject, formsPackage + DOT + formShortClassName);
		String fmSourceFileFullPath = iFileJava.getFullPath().toString().replace(DOT_JAVA, DOT_IUSCLFM);
		IFile iFileFM = (IFile) iFileJava.getWorkspace().getRoot().findMember(fmSourceFileFullPath);
		IusCLDesignUtils.openActivateFileEditor(iFileFM);

		return true;
	}
}
