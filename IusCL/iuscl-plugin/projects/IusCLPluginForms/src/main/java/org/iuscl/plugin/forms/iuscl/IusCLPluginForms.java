/* ****************************************************************************************************
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
**************************************************************************************************** */
package org.iuscl.plugin.forms.iuscl;

import static org.iuscl.forms.IusCLApplication.APP;

/* **************************************************************************************************** */
public class IusCLPluginForms {

	/* Program */
	public static void main(String[] args) {

		/* Initialize the application */
		APP.initialize();

		/* Auto-create forms */
		APP pluginTestForm = new IusCLPluginTestForm();
		//IusCLPluginActionsBaseForm pluginActionsBaseForm = new IusCLPluginActionsBaseForm();

		/* The main form */
		APP.setMainForm(pluginTestForm);

		/* Application loop */
		APP.run();
	}
}
