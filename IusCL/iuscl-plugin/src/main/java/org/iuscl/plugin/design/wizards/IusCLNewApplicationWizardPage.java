/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design.wizards;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.iuscl.plugin.preferences.IusCLDesignPreferences;
import org.iuscl.sysutils.IusCLFileUtils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class IusCLNewApplicationWizardPage extends WizardPage {

	private static final String EMPTY_STRING = "";
	private static final String DOT = ".";
	private static final String IUSCL = "iuscl";
	
	Text projectNameText;
	Text projectLocationText;
	Text packageNameText;
	Text formNameText;

	Label projectPathLabel;
	Label packageLabel;
	Label formInstanceNameLabel;

	public IusCLNewApplicationWizardPage() {
		super("IusCLNewApplicationWizardPage");
		setTitle("IusCL Application");
		setDescription("This wizard creates a new IusCL Application.");
	}

	public void createControl(Composite parent) {
		parent.setSize(800, 640);
		Font fontNormal = parent.getFont();
		FontData oldFontData = fontNormal.getFontData()[0];
		Font fontItalic = new Font(Display.getCurrent(), oldFontData.getName(), oldFontData.getHeight(), SWT.ITALIC);

		/* Wizard layout */
		Composite container = new Composite(parent, SWT.NULL);
		GridLayout layout = new GridLayout();
		container.setLayout(layout);
		layout.numColumns = 3;
		layout.verticalSpacing = 8;

		/* Project name */
		Label label = new Label(container, SWT.NULL);
		label.setText("Project name");

		projectNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
		projectNameText.setText(IusCLDesignPreferences.getNewAppProjectName());
		GridData gd = new GridData(GridData.FILL_HORIZONTAL);
		projectNameText.setLayoutData(gd);
		projectNameText.addModifyListener(_ -> dialogChanged());

		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);

		/* Horizontal separator */
		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);

		/* Project location */
		label = new Label(container, SWT.NULL);
		label.setText("Project location");

		projectLocationText = new Text(container, SWT.BORDER | SWT.SINGLE);
		projectLocationText.setText(IusCLDesignPreferences.getNewAppProjectLocation());
		gd = new GridData(GridData.FILL_HORIZONTAL);
		projectLocationText.setLayoutData(gd);
		projectLocationText.addModifyListener(_ -> dialogChanged());

		Button button = new Button(container, SWT.PUSH);
		button.setText("Change...");
		button.addSelectionListener(SelectionListener.widgetSelectedAdapter(_ -> handleBrowse()));

		label = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);
		label.setText("The project will be created in:");

		projectPathLabel = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		projectPathLabel.setLayoutData(gd);
		projectPathLabel.setFont(fontItalic);

		/* Horizontal separator */
		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);

		/* Package name */
		label = new Label(container, SWT.NULL);
		label.setText("Package name");

		packageNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		packageNameText.setLayoutData(gd);
		packageNameText.setText(IusCLDesignPreferences.getNewAppPackageName());
		packageNameText.addModifyListener(_ -> dialogChanged());

		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);

		label = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);
		label.setText("The application classes will be generated in:");

		packageLabel = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		packageLabel.setLayoutData(gd);
		packageLabel.setFont(fontItalic);

		/* Horizontal separator */
		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);

		/* Main form name */
		label = new Label(container, SWT.NULL);
		label.setText("Form name");

		formNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		formNameText.setLayoutData(gd);
		formNameText.setText(IusCLDesignPreferences.getNewAppFormName());
		formNameText.addModifyListener(_ -> dialogChanged());

		label = new Label(container, SWT.NULL);
		label.setText(EMPTY_STRING);

		label = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		label.setLayoutData(gd);
		label.setText("The form instance name will be:");

		formInstanceNameLabel = new Label(container, SWT.NULL);
		gd = new GridData(GridData.FILL_HORIZONTAL);
		gd.horizontalSpan = 3;
		formInstanceNameLabel.setLayoutData(gd);
		formInstanceNameLabel.setFont(fontItalic);

		dialogChanged();
		setControl(container);
	}

	private void handleBrowse() {
		DirectoryDialog directoryDialog = new DirectoryDialog(getShell());
		directoryDialog.setFilterPath(getProjectLocation());
		directoryDialog.setText("Project location");
		directoryDialog.setMessage("Select project location");
		String newPath = directoryDialog.open();
		if (newPath != null) {
			projectLocationText.setText(newPath);
		}
	}

	private void dialogChanged() {
		if (getProjectName().isEmpty()) {
			updateStatus("Project name must be specified");
			return;
		}

		String projectNameFirstLetter = getProjectName().substring(0, 1);
		if (!projectNameFirstLetter.equals(projectNameFirstLetter.toUpperCase())) {
			updateStatus("Project name must start with an upper case letter (is the name of the application class)");
			return;
		}

		if (getProjectLocation().isEmpty()) {
			updateStatus("Project location must be specified");
			return;
		}
		

		String projectPath = getProjectPath();
		if (IusCLFileUtils.folderExists(projectPath)) {
			projectPathLabel.setText(projectPath + " (Already exists; it will be deleted)");
		} else {
			projectPathLabel.setText(projectPath);
		}
		// if (getProjectLocation().replace('\\', '/').indexOf('/', 1) > 0) {
		// updateStatus("Project location must be valid");
		// return;
		// }

		if (getPackageName().isEmpty()) {
			updateStatus("Package name must be specified");
			return;
		}

		packageLabel.setText(getPackageName() + DOT + IUSCL);
		
		if (getFormName().isEmpty()) {
			updateStatus("Form name must be specified");
			return;
		}

		String formNameFirstLetter = getFormName().substring(0, 1);
		if (!formNameFirstLetter.equals(formNameFirstLetter.toUpperCase())) {
			updateStatus("Form name must start with an upper case letter (is the name of the main form class)");
			return;
		}

		formInstanceNameLabel.setText(formNameFirstLetter.toLowerCase() + getFormName().substring(1));

		updateStatus(null);
	}

	public void updateStatus(String message) {
		setErrorMessage(message);
		setPageComplete(message == null);
	}

	public String getProjectName() {
		return projectNameText.getText().trim();
	}

	public String getProjectLocation() {
		return projectLocationText.getText().trim();
	}

	public String getProjectPath() {
		return IusCLFileUtils.createPathName(getProjectLocation(),  getProjectName());
	}

	public String getPackageName() {
		return packageNameText.getText().trim();
	}

	public String getPackagePath() {
		return getPackageName() + DOT + IUSCL;
	}

	public String getFormName() {
		return formNameText.getText().trim();
	}
}
