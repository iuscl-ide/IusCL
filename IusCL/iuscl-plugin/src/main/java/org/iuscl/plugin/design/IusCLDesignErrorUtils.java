/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.MultiStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.ErrorDialog;
import org.eclipse.swt.widgets.Display;
import org.iuscl.plugin.IusCLPlugin;

import lombok.experimental.UtilityClass;

@UtilityClass
public class IusCLDesignErrorUtils {

	public void showEclipseErrorDialog(String message, Throwable exception) {
		List<Status> childStatuses = new ArrayList<>();
		StackTraceElement[] stackTraces = exception.getStackTrace();
		for (StackTraceElement stackTrace : stackTraces) {
			Status status = new Status(IStatus.ERROR, IusCLPlugin.PLUGIN_ID, stackTrace.toString());
			childStatuses.add(status);
		}
		MultiStatus multiStatus = new MultiStatus(IusCLPlugin.PLUGIN_ID, IStatus.ERROR,
				childStatuses.toArray(new Status[] {}), exception.toString(), exception);
		ErrorDialog.openError(Display.getCurrent().getActiveShell(), "IusCL Plugin Exception", message, multiStatus);
	}
}
