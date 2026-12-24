/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.actions;

import java.text.MessageFormat;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IFileEditorInput;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.iuscl.forms.IusCLForm.IusCLModalResult;
import org.iuscl.plugin.design.IusCLDesignApplicationSettings;
import org.iuscl.plugin.design.IusCLDesignUtils;
import org.iuscl.plugin.forms.IusCLPluginApplicationSettingsForm;
import org.iuscl.sysutils.IusCLStrUtils;
import org.jboss.forge.roaster.model.source.FieldSource;
import org.jboss.forge.roaster.model.source.JavaClassSource;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IusCLApplicationSettingsAction implements IWorkbenchWindowActionDelegate {

	private static final String APPLICATION_TITLE_FIELD_NAME = "APPLICATION_TITLE";
	private static final String APPLICATION_MAIN_ICON_FIELD_NAME = "APPLICATION_MAIN_ICON";
	
	IWorkbenchWindow iWorkbenchWindow;

	public void run(IAction action) {
		if (iWorkbenchWindow.getActivePage() != null && iWorkbenchWindow.getActivePage().getActiveEditor() == null) {
			MessageDialog.openInformation(iWorkbenchWindow.getShell(), "Application Settings",
					"No editor is open, so the project/application is not known");
			return;
		}

		/* Project */
		IEditorPart iEditorPart = iWorkbenchWindow.getActivePage().getActiveEditor();
		IFileEditorInput iFileEditorInput = (IFileEditorInput) iEditorPart.getEditorInput();
		IFile iFile = iFileEditorInput.getFile();
		IProject iProject = iFile.getProject();
		String projectFolder = iProject.getLocation().toOSString();
		String projectName = iProject.getName();

		IusCLDesignApplicationSettings designApplicationSettings = IusCLDesignUtils.loadDesignApplicationSettings(iProject);

		/* Application title */
		String applicationTitle = "";
		if (designApplicationSettings != null && designApplicationSettings.getApplicationTitle() != null) {
			applicationTitle = designApplicationSettings.getApplicationTitle();
		}

		/* Application icon */
		String applicationIconFileOSPath = null;
		String mainIconResRelativePath = null;
		if (designApplicationSettings != null && designApplicationSettings.getApplicationMainIcon() != null) {
			mainIconResRelativePath = designApplicationSettings.getApplicationMainIcon();
		}
		if (mainIconResRelativePath != null) {
			applicationIconFileOSPath = IusCLDesignUtils.findResOSPathFromProjectRelativePath(iProject, mainIconResRelativePath);
		}

		/* The form */
		IusCLPluginApplicationSettingsForm applicationSettingsForm = new IusCLPluginApplicationSettingsForm();

		applicationSettingsForm.setApplicationSettings(projectFolder, projectName, applicationTitle, applicationIconFileOSPath);
		IusCLModalResult modalResult = applicationSettingsForm.showModal();
		if (modalResult != IusCLModalResult.mrOk) {
			return;
		}
		String newApplicationTitle = applicationSettingsForm.getApplicationTitle();
		String newApplicationIconFileOSPath = applicationSettingsForm.getApplicationIconFileOSPath();
		applicationSettingsForm.release();

		/* Application title */
		if (!IusCLStrUtils.equalValues(applicationTitle, newApplicationTitle)) {
			IusCLDesignUtils.saveDesignApplicationJdomElementValue(iProject, IusCLDesignApplicationSettings.APPLICATION_TITLE, newApplicationTitle);
			if (designApplicationSettings != null && designApplicationSettings.getApplicationTitleDeclarationClass() != null) {
				insertDeclarationClassField(iProject, designApplicationSettings.getApplicationTitleDeclarationClass(), APPLICATION_TITLE_FIELD_NAME, newApplicationTitle);
			}
		}

		/* Application icon */
		if (!IusCLStrUtils.equalValues(applicationIconFileOSPath, newApplicationIconFileOSPath)) {
			String newApplicationIconResRelativePath = IusCLDesignUtils.findResProjectRelativePathFromOSPath(iProject, newApplicationIconFileOSPath);
			if (newApplicationIconResRelativePath == null) {
				/* Not found in project, copy? */
			} else {
				IusCLDesignUtils.saveDesignApplicationJdomElementValue(iProject, IusCLDesignApplicationSettings.APPLICATION_MAIN_ICON,
						newApplicationIconResRelativePath);
				if (designApplicationSettings != null && designApplicationSettings.getApplicationMainIconDeclarationClass() != null) {
					insertDeclarationClassField(iProject, designApplicationSettings.getApplicationMainIconDeclarationClass(), APPLICATION_MAIN_ICON_FIELD_NAME,
							newApplicationIconResRelativePath);
				}
			}
		}
	}

	private void insertDeclarationClassField(IProject iProject, String declarationClassCanonicalName, String declarationClassFieldName, String declarationClassFieldValue) {
		String declarationClassFileOSPath = IusCLDesignUtils.findJavaClassOSPathInProject(iProject, declarationClassCanonicalName);
		if (declarationClassFileOSPath == null) {
			return;
		}
		JavaClassSource declarationJavaClassSource = IusCLDesignUtils.loadJavaClassSourceFromFile(declarationClassFileOSPath);
		if (declarationJavaClassSource == null) {
			return;
		}
		if (declarationJavaClassSource.hasField(declarationClassFieldName)) {
			FieldSource<?> declarationClassField = declarationJavaClassSource.getField(declarationClassFieldName);
			declarationClassField.setStringInitializer(declarationClassFieldValue);
		} else {
			String applicationTitleField = MessageFormat.format("public static final String {0} = \"{1}\";", declarationClassFieldName,
					declarationClassFieldValue);
			declarationJavaClassSource.addField(applicationTitleField);
		}
		/* Comments / Replacements / Enters */
		IusCLStrUtils.saveStringToFile(declarationJavaClassSource.toUnformattedString(), declarationClassFileOSPath);

		IusCLDesignUtils.openActivateFileEditor(iProject.getFile((new Path(declarationClassFileOSPath)).makeRelativeTo(iProject.getLocation())));
	}

	public void selectionChanged(IAction action, ISelection selection) {
		/* */
	}

	public void dispose() {
		/* */
	}

	public void init(IWorkbenchWindow window) {
		this.iWorkbenchWindow = window;
	}
}
