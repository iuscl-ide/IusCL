package org.iuscl.plugin.design;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@AllArgsConstructor
public class IusCLDesignRectangle {

	String left;
	String top;
	String width;
	String height;
}
