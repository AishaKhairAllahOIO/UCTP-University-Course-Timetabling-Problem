
package model;

import java.util.Locale;

public class Course {

    private final String name;
    private final String normalizedName;
    private String code;

    public Course(String name, String code) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Course name cannot be null or empty"
            );
        }

        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Course code cannot be null or empty"
            );
        }

        this.name = normalizeSpaces(name);
        this.normalizedName = normalizeName(this.name);
        this.code = code.trim();
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Course code cannot be null or empty"
            );
        }

        this.code = code.trim();
    }

    private static String normalizeSpaces(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }

    private static String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Course)) {
            return false;
        }

        Course other = (Course) obj;

        return normalizedName.equals(other.normalizedName);
    }

    @Override
    public int hashCode() {
        return normalizedName.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
