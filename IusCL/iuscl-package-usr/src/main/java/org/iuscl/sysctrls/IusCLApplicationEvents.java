/*
IusCL - http://iuscl.org

This software is distributed under the terms of:
Eclipse Public License v1.0 - http://www.eclipse.org/org/documents/epl-v10.html
*/

package org.iuscl.sysctrls;

import static org.iuscl.forms.IusCLApplication.APP;

import org.iuscl.classes.IusCLComponent;
import org.iuscl.events.IusCLMessageEvent;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class IusCLApplicationEvents extends IusCLComponent {

	@Getter
	boolean enabled = false;

	@Getter
	@Setter
	IusCLMessageEvent onMessage = null;

	public IusCLApplicationEvents(IusCLComponent aOwner) {
		super(aOwner);

		defineProperty("Enabled", IusCLPropertyType.ptBoolean, "false");

		defineProperty("OnMessage", IusCLPropertyType.ptEvent, null, IusCLMessageEvent.class);

	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;

		if (APP.getApplicationEvents().indexOf(this) == -1) {
			if (enabled) {
				APP.getApplicationEvents().add(this);
			}
		} else {
			if (!enabled) {
				APP.getApplicationEvents().remove(this);
			}
		}
	}
}
