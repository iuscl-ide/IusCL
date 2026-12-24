/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design.wizards;

import java.text.MessageFormat;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.iuscl.plugin.design.IusCLDesignApplicationSettings;
import org.iuscl.plugin.design.IusCLDesignRectangle;
import org.iuscl.plugin.design.IusCLDesignUtils;
import org.iuscl.sysutils.IusCLFileUtils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IusCLNewFormWizard extends Wizard implements INewWizard {

	private static final String DOT = ".";
	private static String DOT_JAVA = ".java";
	private static String DOT_IUSCLFM = ".iusclfm";

	IusCLNewFormWizardPage newFormWizardPage;
	ISelection selection;

	public void init(IWorkbench workbench, IStructuredSelection selection) {
		this.selection = selection;
		this.setWindowTitle("New IusCL Form");
		this.setDefaultPageImageDescriptor(
				ImageDescriptor.createFromURL(this.getClass().getResource("/resources/images/IusCLFormDesignWizardBanner.png")));
	}

	@Override
	public void addPages() {
		newFormWizardPage = new IusCLNewFormWizardPage(selection);
		addPage(newFormWizardPage);
	}

	public boolean performFinish() {
		String containerName = newFormWizardPage.getContainerName();
		String formShortClassName = newFormWizardPage.getFormName();
		String parentFormCanonicalClassName = newFormWizardPage.getParentFormCanonicalName();
		String varFormName = formShortClassName.substring(0, 1).toLowerCase() + formShortClassName.substring(1);
		IusCLDesignRectangle formDimensions = new IusCLDesignRectangle(newFormWizardPage.getFormLeft(),
				newFormWizardPage.getFormTop(), newFormWizardPage.getFormWidth(),
				newFormWizardPage.getFormHeight());

		boolean autoCreateForm = newFormWizardPage.getAutoCreateForm();
		boolean isMainForm = newFormWizardPage.getMainForm();

		/* Container */
		IWorkspaceRoot workspaceRoot = ResourcesPlugin.getWorkspace().getRoot();
		IResource iResource = workspaceRoot.findMember(new Path(containerName));
		if (iResource == null || !iResource.exists() || !(iResource instanceof IContainer)) {
			String statusMessage = MessageFormat.format("Container \"{0}\" does not exists.", containerName);
			newFormWizardPage.updateStatus(statusMessage);
			return false;
		}

		/* Project */
		IProject iProject = iResource.getProject();
		IContainer iContainer = (IContainer) iResource;
		IFile iFileJavaForm = iContainer.getFile(new Path(formShortClassName + DOT_JAVA));
		String formJavaFilePath = iFileJavaForm.getLocation().toOSString();
		if (IusCLFileUtils.fileExists(formJavaFilePath)) {
			String statusMessage = MessageFormat.format("Form file \"{0}\" already exists.", formJavaFilePath);
			newFormWizardPage.updateStatus(statusMessage);
			return false;
		}
		String formsJavaPath = IusCLFileUtils.extractFilePath(formJavaFilePath);
		
		/* Package */
		String formsPackage = IusCLDesignUtils.findPackageElementName(iProject, containerName);
		if (formsPackage == null) {
			return false;
		}
		
		/* Form class + iusclfm */
		IusCLNewWizardUtils.createNewForm(formsJavaPath, formsPackage, formShortClassName, varFormName, parentFormCanonicalClassName, formDimensions);
		/* Application auto create main form */
		if (autoCreateForm) {
			IusCLDesignApplicationSettings projectSettings = IusCLDesignUtils.loadDesignApplicationSettings(iProject);
			if (projectSettings != null) {
				String autoCreateFormsDeclarationClass = projectSettings.getAutoCreateFormsDeclarationClass();
				String autoCreateFormsDeclarationClassOSPath = IusCLDesignUtils.findJavaClassOSPathInProject(iProject, autoCreateFormsDeclarationClass);
				IusCLNewWizardUtils.addAutoCreateForm(autoCreateFormsDeclarationClassOSPath, formsPackage, formShortClassName, varFormName, isMainForm);
				/* Open auto-create Java class file */
				IusCLNewWizardUtils.openJavaFileInIDE(iProject, autoCreateFormsDeclarationClass);
			}
		}

		/* Refresh project */
		IusCLDesignUtils.refreshProject(iProject);
		/* Build project */
		IusCLDesignUtils.buildProject(iProject);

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
