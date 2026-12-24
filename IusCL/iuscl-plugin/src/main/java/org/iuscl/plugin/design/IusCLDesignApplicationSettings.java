/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.plugin.design;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@AllArgsConstructor
public class IusCLDesignApplicationSettings {

	public static final String APPLICATION_VERSION = "applicationVersion";
	public static final String APPLICATION_TITLE = "applicationTitle";
	public static final String APPLICATION_TITLE_DECLARATION_CLASS = "applicationTitleDeclarationClass";
	public static final String APPLICATION_MAIN_ICON = "applicationMainIcon";
	public static final String APPLICATION_MAIN_ICON_DECLARATION_CLASS = "applicationMainIconDeclarationClass";
	public static final String AUTO_CREATE_FORMS_DECLARATION_CLASS = "autoCreateFormsDeclarationClass";
	public static final String APPLICATION_RESOURCES_FOLDER_RELATIVE_PATH = "applicationResourcesFolderRelativePath";
	
	String applicationVersion;
	String applicationTitle;
	String applicationTitleDeclarationClass;
	String applicationMainIcon;
	String applicationMainIconDeclarationClass;
	String autoCreateFormsDeclarationClass;
	String applicationResourcesFolderRelativePath;
}
