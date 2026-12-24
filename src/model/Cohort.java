package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Cohort
{
    private final AcademicYear academicYear;
    private final AcademicLevel academicLevel;
    private final Specialization specialization;
    private final List<StudentGroup> groups;
    private Curriculum curriculum;

    public Cohort(AcademicYear academicYear, AcademicLevel academicLevel, Specialization specialization)
    {

        if (academicYear == null)
        {
            throw new IllegalArgumentException("Academic year cannot be null");
        }

        if (academicLevel == null)
        {
            throw new IllegalArgumentException("Academic level cannot be null");
        }

        if (specialization == null)
        {
            throw new IllegalArgumentException("Specialization cannot be null");
        }

        this.academicYear = academicYear;
        this.academicLevel = academicLevel;
        this.specialization = specialization;
        this.groups = new ArrayList<>();
    }

    public AcademicYear getAcademicYear()
    {
        return academicYear;
    }

    public AcademicLevel getAcademicLevel()
    {
        return academicLevel;
    }

    public Specialization getSpecialization()
    {
        return specialization;
    }

    public List<StudentGroup> getGroups()
    {
        return Collections.unmodifiableList(groups);
    }

    public Curriculum getCurriculum()
    {
        return curriculum;
    }

    public void addGroup(StudentGroup group)
    {

        if (group == null)
        {
            throw new IllegalArgumentException("Group cannot be null");
        }

        if (group.getCohort() != null && group.getCohort() != this)
        {
            throw new IllegalArgumentException("Group already belongs to another cohort");
        }

        for (StudentGroup existing : groups)
        {
            if (existing.getName().equals(group.getName()))
            {
                throw new IllegalArgumentException("A group with this name already exists in the cohort");
            }
        }

        if (!groups.contains(group))
        {
            groups.add(group);
            group.setCohort(this);
        }
    }

    void setCurriculum(Curriculum curriculum)
    {

        if (curriculum == null)
        {
            throw new IllegalArgumentException("Curriculum cannot be null");
        }

        if (this.curriculum != null && this.curriculum != curriculum)
        {
            throw new IllegalStateException("This cohort already has a curriculum");
        }

        this.curriculum = curriculum;
    }

    @Override
    public boolean equals(Object obj)
    {

        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof Cohort))
        {
            return false;
        }

        Cohort other = (Cohort) obj;

        return academicYear.equals(other.academicYear) && academicLevel == other.academicLevel && specialization == other.specialization;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(academicYear, academicLevel, specialization);
    }

    @Override
    public String toString()
    {
        return academicYear + " - " + academicLevel + " - " + specialization;
    }
}