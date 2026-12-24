package org.iuscl.plugin.design.wizards;

import java.text.MessageFormat;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.jdt.core.ICompilationUnit;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.ui.actions.FormatAllAction;
import org.eclipse.jdt.ui.actions.OrganizeImportsAction;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchSite;
import org.iuscl.classes.IusCLStrings;
import org.iuscl.plugin.design.IusCLDesignRectangle;
import org.iuscl.plugin.design.IusCLDesignUtils;
import org.iuscl.sysutils.IusCLFileUtils;
import org.iuscl.sysutils.IusCLStrUtils;
import org.jboss.forge.roaster.model.source.Import;
import org.jboss.forge.roaster.model.source.JavaClassSource;
import org.jboss.forge.roaster.model.source.MethodSource;
import org.jdom.Document;
import org.jdom.Element;

import lombok.experimental.UtilityClass;

@UtilityClass
public class IusCLNewWizardUtils {

	private static final String NAME = "Name";
	private static final String CAPTION = "Caption";
	private static final String HEIGHT = "Height";
	private static final String LEFT = "Left";
	private static final String TOP = "Top";
	private static final String WIDTH = "Width";
	private static final String DOT = ".";
	private static final String PUT_AUTO_CREATE_FORMS = "putAutoCreateForms";
	private static final String APP_SET_MAIN_FORM_AUTO_CREATE_FORMS_GET = "APP.setMainForm(autoCreateForms.get(";
	private static final String APP_GET_AUTO_CREATE_FORMS = "final Map<String, IusCLForm> autoCreateForms = APP.getAutoCreateForms();";

	public void openJavaFileInIDE(IProject iProject, String javaClassCanonicalName) {
		IFile iFileJava = IusCLDesignUtils.findJavaClassIFileInProject(iProject, javaClassCanonicalName);
		
		/* Open Java file */
		IEditorPart iJavaEditorPart = IusCLDesignUtils.openActivateFileEditor(iFileJava);
		
		IWorkbenchSite workbenchSite = iJavaEditorPart.getSite();
		ICompilationUnit iCompilationUnit = JavaCore.createCompilationUnitFrom(iFileJava);

		/* Organize imports */
		OrganizeImportsAction organizeImportsAction = new OrganizeImportsAction(workbenchSite);
		organizeImportsAction.run(iCompilationUnit);

		/* Format code */
		FormatAllAction formatAllAction = new FormatAllAction(workbenchSite);
		formatAllAction.runOnMultiple(new ICompilationUnit[] { iCompilationUnit });
		iJavaEditorPart.doSave(null);
	}

	public void openOrganizeImportsFormatSave(IEditorPart javaIEditorPart, IFile javaIFile) {
		IWorkbenchSite workbenchSite = javaIEditorPart.getSite();
		ICompilationUnit iCompilationUnit = JavaCore.createCompilationUnitFrom(javaIFile);

		OrganizeImportsAction organizeImportsAction = new OrganizeImportsAction(workbenchSite);
		organizeImportsAction.run(iCompilationUnit);

		FormatAllAction formatAllAction = new FormatAllAction(workbenchSite);
		formatAllAction.runOnMultiple(new ICompilationUnit[] { iCompilationUnit });
		javaIEditorPart.doSave(null);
	}

	public void createNewForm(String filePath, String packageElementName, String formShortClassName, String formName, 
			IusCLDesignRectangle formDimensions) {
		createNewForm(filePath, packageElementName, formShortClassName, formName, null, formDimensions);
	}

	public void createNewForm(String filePath, String packageElementName, String formShortClassName, String formName,
			String parentFormCanonicalClassName, IusCLDesignRectangle formDimensions) {
		/* .java */
		boolean hasParent = false;
		if (IusCLStrUtils.isNotNullNotEmpty(parentFormCanonicalClassName)) {
			hasParent = true;
		}
		
		String javaTemplateContent = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewForm_java__java.template");
		JavaClassSource javaClassSource = IusCLDesignUtils.loadJavaClassSourceFromContent(javaTemplateContent);
		javaClassSource.setPackage(packageElementName);
		javaClassSource.setName(formShortClassName);
		
		Import formImport = javaClassSource.getImport("_parentFormCanonicalClassName_");
		if (hasParent) {
			formImport.setName(parentFormCanonicalClassName);
			String parentFormShortClassName = parentFormCanonicalClassName;
			int lastDotPos = parentFormShortClassName.lastIndexOf(DOT);
			if (lastDotPos > -1) {
				parentFormShortClassName = parentFormShortClassName.substring(lastDotPos + 1);
			}
			javaClassSource.setSuperType(parentFormShortClassName);
		} else {
			formImport.setName("org.iuscl.forms.IusCLForm");
			javaClassSource.setSuperType("IusCLForm");
		}
		/* Comments / Replacements / Enters */
		IusCLStrUtils.saveStringToFile(javaClassSource.toUnformattedString(), IusCLFileUtils.createPathName(filePath, formShortClassName + ".java"));

		/* .iusclfm */
		String iusclfmContents = IusCLDesignUtils.loadTextFromTemplate("IusCLDesignNewForm_iusclfm__xml.template");
		Document iusclfmJdomDocument = IusCLDesignUtils.loadJdomDocumentFromString(iusclfmContents);
		Element iusclfmJdomRootElement = iusclfmJdomDocument.getRootElement();
		iusclfmJdomRootElement.getChild(NAME).setText(formName);
		if (hasParent) {
			iusclfmJdomRootElement.removeChild(CAPTION);
			iusclfmJdomRootElement.removeChild(HEIGHT);
			iusclfmJdomRootElement.removeChild(LEFT);
			iusclfmJdomRootElement.removeChild(TOP);
			iusclfmJdomRootElement.removeChild(WIDTH);
		} else {
			iusclfmJdomRootElement.getChild(CAPTION).setText(formShortClassName + " " + CAPTION);
			iusclfmJdomRootElement.getChild(HEIGHT).setText(formDimensions.getHeight());
			iusclfmJdomRootElement.getChild(LEFT).setText(formDimensions.getLeft());
			iusclfmJdomRootElement.getChild(TOP).setText(formDimensions.getTop());
			iusclfmJdomRootElement.getChild(WIDTH).setText(formDimensions.getWidth());
		}
		IusCLDesignUtils.saveJdomDocument(iusclfmJdomDocument, IusCLFileUtils.createPathName(filePath, formShortClassName + ".iusclfm"));
	}
	
	public void addAutoCreateForm(String autoCreateFormsDeclarationClassOSPath, String formClassPackage, String formShortClassName,
			String varFormName, boolean isMainForm) {
		/* Auto-create declaration class */ 
		JavaClassSource autoCreateFormsClassSource = IusCLDesignUtils.loadJavaClassSourceFromFile(autoCreateFormsDeclarationClassOSPath);
		if (!autoCreateFormsClassSource.hasMethodSignature(PUT_AUTO_CREATE_FORMS)) {
			return;
		}
		
		/* Add form declaration */
		String formFullClassName = formClassPackage + DOT + formShortClassName;
		autoCreateFormsClassSource.addImport(formFullClassName);
		
		MethodSource<JavaClassSource> putAutoCreateFormsMethod = autoCreateFormsClassSource.getMethod(PUT_AUTO_CREATE_FORMS);
		IusCLStrings autoCreateFormsMethodBodyStrings = new IusCLStrings();
		autoCreateFormsMethodBodyStrings.setText(putAutoCreateFormsMethod.getBody());

		String putAutoCreateForm = MessageFormat.format("autoCreateForms.put(\"{0}\", new {1}());", varFormName, formShortClassName);			
		autoCreateFormsMethodBodyStrings.add(putAutoCreateForm);
		
		/* Set as main form */
		String mainFormLine = null;
		int mainFormSetIndex = -1;
		for (int index = 0; index < autoCreateFormsMethodBodyStrings.size(); index++) {
			String line = autoCreateFormsMethodBodyStrings.get(index);
			if (line.contains(APP_SET_MAIN_FORM_AUTO_CREATE_FORMS_GET)) {
				mainFormSetIndex = index;
			}
		}
		if (mainFormSetIndex > -1) {
			mainFormLine = autoCreateFormsMethodBodyStrings.get(mainFormSetIndex);
			autoCreateFormsMethodBodyStrings.delete(mainFormSetIndex);
		}
		if (isMainForm) {
			mainFormLine = MessageFormat.format("_MAIN_FORM_COMMENT_APP.setMainForm(autoCreateForms.get(\"{0}\"));", varFormName);
		}
		if (mainFormLine != null) {
			autoCreateFormsMethodBodyStrings.add(mainFormLine);
		}
		putAutoCreateFormsMethod.setBody(autoCreateFormsMethodBodyStrings.getText());
		
		/* Comments / Replacements / Enters */
		String lineSep = IusCLDesignUtils.getEclipseLineSep();
		String javaContent = autoCreateFormsClassSource.toUnformattedString();
		javaContent = javaContent.replace(APP_GET_AUTO_CREATE_FORMS, APP_GET_AUTO_CREATE_FORMS + lineSep);
		if (mainFormLine != null) {
			javaContent = javaContent.replace("_MAIN_FORM_COMMENT_", lineSep + "/* The main form */" + lineSep);	
		}
		IusCLStrUtils.saveStringToFile(javaContent, autoCreateFormsDeclarationClassOSPath);
	}
}
