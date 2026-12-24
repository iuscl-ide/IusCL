/*
IusCL application - iuscl.org
*/

package com.sampleproject.iuscl;

import org.iuscl.forms.IusCLApplication;

/**
 * IusCL application
 */
public class SampleProject {

	public static final String APPLICATION_TITLE = "IusCL Application Title";
	public static final String APPLICATION_MAIN_ICON_RESOURCE_PATH = "resources/application/MAINICON.ico";

	/* Auto-create forms */
	public static final MainForm mainForm = new MainForm();

	public static Form5 form5 = new Form5();

	public static Form13 form13 = new Form13();

	public static Form16 form16 = new Form16();

	/**
	 * Application start
	 */
	public static void run() {
		/* Initialize the application */
		IusCLApplication.initialize();
		IusCLApplication.setTitle(APPLICATION_TITLE);
		IusCLApplication.setMainIconResourcePath(APPLICATION_MAIN_ICON_RESOURCE_PATH);

		/* The main form */
		IusCLApplication.setMainForm(form16);

		/* Application loop */
		IusCLApplication.run();
	}

	public static void main(String[] args) {
		/* Run the application */
		run();
	}
}