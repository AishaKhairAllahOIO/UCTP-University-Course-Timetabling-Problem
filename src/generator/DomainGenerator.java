
package generator;

import model.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DomainGenerator {

    public Map<Activity, List<ActivityOption>> generateDomains(
            List<Activity> activities,
            List<Teacher> teachers,
            List<Room> rooms,
            List<FixedActivity> fixedActivities) {

        validateList(activities, "Activities");
        validateList(teachers, "Teachers");
        validateList(rooms, "Rooms");
        validateList(fixedActivities, "Fixed activities");

        validateNoDuplicates(activities, "Activities");
        validateNoDuplicates(teachers, "Teachers");
        validateNoDuplicates(rooms, "Rooms");

        Map<Activity, List<ActivityOption>> domains =
                new LinkedHashMap<Activity, List<ActivityOption>>();

        for (Activity activity : activities) {

            List<ActivityOption> options =
                    generateDomainForActivity(
                            activity,
                            teachers,
                            rooms,
                            fixedActivities
                    );

            domains.put(activity, options);
        }

        return domains;
    }

    private List<ActivityOption> generateDomainForActivity(
            Activity activity,
            List<Teacher> teachers,
            List<Room> rooms,
            List<FixedActivity> fixedActivities) {

        List<ActivityOption> domain =
                new ArrayList<ActivityOption>();

        List<Teacher> eligibleTeachers =
                getEligibleTeachers(activity);

        RoomType requiredRoomType =
                getRequiredRoomType(activity);

        for (Teacher teacher : eligibleTeachers) {

            if (!teachers.contains(teacher)) {
                throw new IllegalArgumentException(
                        "An eligible teacher is missing "
                                + "from the problem teachers list: "
                                + teacher
                );
            }

            for (Room room : rooms) {

                if (room.getType() != requiredRoomType) {
                    continue;
                }

                for (DayOfWeek day : DayOfWeek.values()) {

                    for (int startPeriod = 0;
                         startPeriod < 9;
                         startPeriod++) {

                        if (!isWithinDailyLimit(
                                activity,
                                startPeriod)) {
                            continue;
                        }

                        if (!areResourcesAvailable(
                                activity,
                                day,
                                startPeriod,
                                teacher,
                                room)) {
                            continue;
                        }

                        if (conflictsWithFixedActivities(
                                activity,
                                day,
                                startPeriod,
                                teacher,
                                room,
                                fixedActivities)) {
                            continue;
                        }

                        ActivityOption option =
                                new ActivityOption(
                                        day,
                                        startPeriod,
                                        teacher,
                                        room
                                );

                        domain.add(option);
                    }
                }
            }
        }

        return domain;
    }

    private List<Teacher> getEligibleTeachers(
            Activity activity) {

        CourseOffering offering =
                activity.getCourseOffering();

        if (activity.getType() == ActivityType.THEORY) {
            return offering.getTheoryTeachers();
        }

        return offering.getPracticalTeachers();
    }

    private RoomType getRequiredRoomType(
            Activity activity) {

        if (activity.getType() == ActivityType.THEORY) {
            return RoomType.LECTURE_HALL;
        }

        return RoomType.LAB;
    }

    private boolean isWithinDailyLimit(
            Activity activity,
            int startPeriod) {

        return startPeriod + activity.getDuration() <= 9;
    }

    private boolean areResourcesAvailable(
            Activity activity,
            DayOfWeek day,
            int startPeriod,
            Teacher teacher,
            Room room) {

        int endPeriod =
                startPeriod + activity.getDuration();

        for (int period = startPeriod;
             period < endPeriod;
             period++) {

            TimeSlot timeSlot =
                    new TimeSlot(day, period);

            if (!teacher.isAvailable(timeSlot)) {
                return false;
            }

            if (!room.isAvailable(timeSlot)) {
                return false;
            }
        }

        return true;
    }

    private boolean conflictsWithFixedActivities(
            Activity activity,
            DayOfWeek day,
            int startPeriod,
            Teacher teacher,
            Room room,
            List<FixedActivity> fixedActivities) {

        int endPeriod =
                startPeriod + activity.getDuration();

        for (FixedActivity fixed : fixedActivities) {

            if (fixed.getDay() != day) {
                continue;
            }

            boolean overlaps =
                    startPeriod < fixed.getEndPeriod()
                            && fixed.getStartPeriod() < endPeriod;

            if (!overlaps) {
                continue;
            }

            boolean sameTeacher =
                    fixed.getTeacher() == teacher;

            boolean sameRoom =
                    fixed.getRoom() == room;

            if (sameTeacher || sameRoom) {
                return true;
            }
        }

        return false;
    }

    private <T> void validateList(
            List<T> list,
            String name) {

        if (list == null) {
            throw new IllegalArgumentException(
                    name + " list cannot be null"
            );
        }

        if (list.contains(null)) {
            throw new IllegalArgumentException(
                    name + " list cannot contain null"
            );
        }
    }

    private <T> void validateNoDuplicates(
            List<T> list,
            String name) {

        for (int i = 0; i < list.size(); i++) {

            for (int j = i + 1; j < list.size(); j++) {

                if (list.get(i) == list.get(j)) {
                    throw new IllegalArgumentException(
                            name + " list contains the same object twice"
                    );
                }
            }
        }
    }
}
