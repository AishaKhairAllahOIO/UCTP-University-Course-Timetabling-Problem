
package test;

import constraint.ConstraintChecker;
import generator.ActivityGenerator;
import generator.DomainGenerator;
import model.*;
import problem.SchedulingProblem;
import result.SchedulingResult;
import search.BacktrackingSolver;
import search.SearchState;

import java.time.LocalDate;
import java.util.*;

public class BenchmarkCase {

    private static final int PERIOD_COUNT = 9;
    private static final int MIN_COURSES = 1;
    private static final int MAX_COURSES = 5;

    public static void main(String[] args) {

        validateArguments(args);

        int courseCount = Integer.parseInt(args[0]);
        int groupCount = Integer.parseInt(args[1]);

        boolean constrained = args.length > 2
                && Boolean.parseBoolean(args[2]);

        long totalStart = System.nanoTime();

        printHeader("BENCHMARK CASE");

        System.out.println("Courses             : " + courseCount);
        System.out.println("Groups              : " + groupCount);
        System.out.println("Periods per day     : " + PERIOD_COUNT);
        System.out.println("Teacher availability: "
                + (constrained ? "CONSTRAINED" : "FULL"));

        // -------------------------------------------------
        // 1. Generate available time slots
        // -------------------------------------------------

        Set<TimeSlot> available = createFullAvailability();

        // -------------------------------------------------
        // 2. Create academic cohort
        // -------------------------------------------------

        Cohort cohort = new Cohort(
                new AcademicYear(
                        LocalDate.of(2026, 9, 1),
                        LocalDate.of(2027, 6, 30)
                ),
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        for (int i = 1; i <= groupCount; i++) {
            cohort.addGroup(new StudentGroup("G" + i));
        }

        Curriculum curriculum = new Curriculum(cohort);

        // -------------------------------------------------
        // 3. Create rooms
        // -------------------------------------------------

        List<Room> rooms = createRooms(available);

        // -------------------------------------------------
        // 4. Create courses and teachers
        // -------------------------------------------------

        Map<String, Teacher> teachers = new LinkedHashMap<>();

        add(
                curriculum,
                teachers,
                available,
                constrained,
                "خوارزميات البحث الذكية",
                "ISA",
                new String[]{
                        "باسل الخطيب",
                        "خالد عمر"
                },
                new String[]{
                        "غفران كسحو",
                        "أناستاسيا الحميري",
                        "محمد لؤي حنيش",
                        "أحمد شحادة",
                        "محمد رحال",
                        "أحمد عبود",
                        "شيماء راجح"
                }
        );

        if (courseCount >= 2) {
            add(
                    curriculum,
                    teachers,
                    available,
                    constrained,
                    "نظم تشغيل 1",
                    "OS1",
                    new String[]{
                            "مثنى خضر"
                    },
                    new String[]{
                            "يوسف الرفاعي",
                            "مصطفى لطف",
                            "شريف الحسامي",
                            "روان القاسم",
                            "لؤي رسلان",
                            "أحمد عبود"
                    }
            );
        }

        if (courseCount >= 3) {
            add(
                    curriculum,
                    teachers,
                    available,
                    constrained,
                    "شبكات عصبونية",
                    "NN",
                    new String[]{
                            "جورج كراز"
                    },
                    new String[]{
                            "مايا عساف",
                            "رهام شعبان",
                            "إسماعيل كريان",
                            "أمامه عوير",
                            "سارة شريفة",
                            "سلمى شيخ الشباب",
                            "هناء الهوشان",
                            "حودت قدور"
                    }
            );
        }

        if (courseCount >= 4) {
            add(
                    curriculum,
                    teachers,
                    available,
                    constrained,
                    "مترجمات",
                    "COMP",
                    new String[]{
                            "عمار النحاس"
                    },
                    new String[]{
                            "إسماعيل كريان",
                            "منال شعبان",
                            "محمد مامو",
                            "راما عمايري",
                            "جودت قدور",
                            "تماضر جباوي"
                    }
            );
        }

        if (courseCount >= 5) {
            add(
                    curriculum,
                    teachers,
                    available,
                    constrained,
                    "هندسة برمجيات 1",
                    "SE1",
                    new String[]{
                            "سعيد أبو طراب"
                    },
                    new String[]{
                            "جود مراد",
                            "أمينة برغش",
                            "سالي الجوالني",
                            "محمد يوسف",
                            "مالك خلوصي",
                            "رضوان علوش"
                    }
            );
        }

        List<Cohort> cohorts = Collections.singletonList(cohort);

        List<Teacher> allTeachers =
                new ArrayList<>(teachers.values());

        List<FixedActivity> fixedActivities =
                new ArrayList<>();

        // -------------------------------------------------
        // 5. Generate activities
        // -------------------------------------------------

        printSection("ACTIVITY GENERATION");

        List<Activity> activities =
                new ActivityGenerator().generateActivities(cohorts);

        int expectedActivities =
                courseCount * (groupCount + 1);

        check(
                activities.size() == expectedActivities,
                "Unexpected activity count. Expected "
                        + expectedActivities
                        + ", found "
                        + activities.size()
        );

        System.out.println("Generated activities : "
                + activities.size());

        // -------------------------------------------------
        // 6. Generate domains
        // -------------------------------------------------

        printSection("DOMAIN GENERATION");

        Map<Activity, List<ActivityOption>> domains =
                new DomainGenerator().generateDomains(
                        activities,
                        allTeachers,
                        rooms,
                        fixedActivities
                );

        long totalDomainValues = 0;
        int emptyDomains = 0;

        for (Activity activity : activities) {

            List<ActivityOption> options =
                    domains.get(activity);

            check(
                    options != null,
                    "Missing domain for activity: " + activity
            );

            if (options.isEmpty()) {
                emptyDomains++;
            }

            totalDomainValues += options.size();

            validateDomain(
                    activity,
                    options,
                    allTeachers,
                    rooms
            );
        }

        check(
                emptyDomains == 0,
                "Some activities have empty domains"
        );

        System.out.println("Generated domains    : "
                + domains.size());

        System.out.println("Total domain values  : "
                + totalDomainValues);

        System.out.println("Empty domains        : "
                + emptyDomains);

        // -------------------------------------------------
        // 7. Build scheduling problem
        // -------------------------------------------------

        SchedulingProblem problem =
                new SchedulingProblem(
                        cohorts,
                        fixedActivities,
                        allTeachers,
                        rooms,
                        activities,
                        domains
                );

        // -------------------------------------------------
        // 8. Run Backtracking Solver
        // -------------------------------------------------

        printSection("SEARCH EXECUTION");

        System.out.println("Algorithm : DFS + Backtracking");
        System.out.println("Search started...");
        System.out.flush();

        long searchStart = System.nanoTime();

        SchedulingResult result =
                new BacktrackingSolver(problem).solve();

        long externalSearchTime =
                System.nanoTime() - searchStart;

        // -------------------------------------------------
        // 9. Print search statistics
        // -------------------------------------------------

        printSection("SEARCH STATISTICS");

        System.out.println("Solution found       : "
                + result.isSuccess());

        System.out.println("Visited states       : "
                + result.getVisitedStates());

        System.out.println("Tested options       : "
                + result.getTestedOptions());

        System.out.println("Rejected options     : "
                + result.getRejectedOptions());

        System.out.println("Backtracks           : "
                + result.getBacktracks());

        System.out.println("Maximum depth        : "
                + result.getMaximumDepth());

        System.out.println("Solver time          : "
                + result.getExecutionTime() + " ms");

        System.out.println("External search time : "
                + externalSearchTime / 1_000_000.0 + " ms");

        // -------------------------------------------------
        // 10. Validate final schedule
        // -------------------------------------------------

        printSection("FINAL SCHEDULE VALIDATION");

        check(
                result.isSuccess(),
                "No valid schedule found"
        );

        check(
                result.getSchedules() != null
                        && !result.getSchedules().isEmpty(),
                "Successful result has no schedules"
        );

        check(
                result.getSchedules().size() == cohorts.size(),
                "Unexpected number of schedules"
        );

        Schedule schedule =
                result.getSchedules().get(0);

        check(
                schedule.getActivities().size()
                        == activities.size(),
                "Incomplete schedule"
        );

        validateFinalSchedule(
                schedule,
                domains,
                fixedActivities
        );

        // -------------------------------------------------
        // 11. Print final execution summary
        // -------------------------------------------------

        long totalTime =
                System.nanoTime() - totalStart;

        printSection("EXECUTION SUMMARY");

        System.out.println("Activities            : "
                + activities.size());

        System.out.println("Total domain values   : "
                + totalDomainValues);

        System.out.println("Validated assignments : "
                + schedule.getActivities().size());

        System.out.println("Total execution time  : "
                + totalTime / 1_000_000.0 + " ms");

        System.out.println();
        System.out.println("ALL BENCHMARK CHECKS PASSED");
        System.out.println();
    }

    // =====================================================
    // Create availability
    // =====================================================

    private static Set<TimeSlot> createFullAvailability() {

        Set<TimeSlot> available = new HashSet<>();

        for (DayOfWeek day : DayOfWeek.values()) {

            for (int period = 0;
                 period < PERIOD_COUNT;
                 period++) {

                available.add(
                        new TimeSlot(day, period)
                );
            }
        }

        return available;
    }

    // =====================================================
    // Create rooms
    // =====================================================

    private static List<Room> createRooms(
            Set<TimeSlot> available) {

        List<Room> rooms = new ArrayList<>();

        String[] halls = {
                "1", "16", "22", "25"
        };

        String[] labs = {
                "F2", "G2", "L1", "G1", "H1",
                "I1", "E2", "C1", "D1", "E1",
                "F1", "K2", "H2", "I2", "J2",
                "L2", "K1", "C2", "D2"
        };

        for (String hall : halls) {
            rooms.add(
                    new Room(
                            hall,
                            RoomType.LECTURE_HALL,
                            available
                    )
            );
        }

        for (String lab : labs) {
            rooms.add(
                    new Room(
                            lab,
                            RoomType.LAB,
                            available
                    )
            );
        }

        return rooms;
    }

    // =====================================================
    // Add course offering
    // =====================================================

    private static void add(
            Curriculum curriculum,
            Map<String, Teacher> teachers,
            Set<TimeSlot> available,
            boolean constrained,
            String name,
            String code,
            String[] theory,
            String[] practical) {

        List<Teacher> theoryTeachers =
                new ArrayList<>();

        List<Teacher> practicalTeachers =
                new ArrayList<>();

        for (String teacherName : theory) {

            Teacher teacher = teachers.get(teacherName);

            if (teacher == null) {

                teacher = new Teacher(
                        teacherName,
                        teacherAvailability(
                                teacherName,
                                available,
                                constrained
                        )
                );

                teachers.put(teacherName, teacher);
            }

            theoryTeachers.add(teacher);
        }

        for (String teacherName : practical) {

            Teacher teacher = teachers.get(teacherName);

            if (teacher == null) {

                teacher = new Teacher(
                        teacherName,
                        teacherAvailability(
                                teacherName,
                                available,
                                constrained
                        )
                );

                teachers.put(teacherName, teacher);
            }

            practicalTeachers.add(teacher);
        }

        CourseOffering offering =
                new CourseOffering(
                        new Course(name, code),
                        null,
                        1,
                        2,
                        2,
                        theoryTeachers,
                        practicalTeachers
                );

        curriculum.addCourseOffering(offering);
    }

    // =====================================================
    // Teacher availability
    // =====================================================

    private static Set<TimeSlot> teacherAvailability(
            String name,
            Set<TimeSlot> available,
            boolean constrained) {

        if (!constrained) {
            return new HashSet<>(available);
        }

        Set<TimeSlot> slots = new HashSet<>();

        // Theory teachers with Tuesday availability.

        if (name.equals("باسل الخطيب")
                || name.equals("خالد عمر")
                || name.equals("مثنى خضر")) {

            for (int period = 0; period < 4; period++) {

                slots.add(
                        new TimeSlot(
                                DayOfWeek.TUESDAY,
                                period
                        )
                );
            }

            return slots;
        }

        // Teachers with Sunday-only availability.

        if (name.equals("أحمد عبود")
                || name.equals("يوسف الرفاعي")
                || name.equals("مصطفى لطف")
                || name.equals("شريف الحسامي")
                || name.equals("روان القاسم")
                || name.equals("لؤي رسلان")) {

            slots.add(
                    new TimeSlot(DayOfWeek.SUNDAY, 0)
            );

            slots.add(
                    new TimeSlot(DayOfWeek.SUNDAY, 1)
            );

            return slots;
        }

        // Remaining teachers:
        // Sunday and Monday, first two periods.

        slots.add(
                new TimeSlot(DayOfWeek.SUNDAY, 0)
        );

        slots.add(
                new TimeSlot(DayOfWeek.SUNDAY, 1)
        );

        slots.add(
                new TimeSlot(DayOfWeek.MONDAY, 0)
        );

        slots.add(
                new TimeSlot(DayOfWeek.MONDAY, 1)
        );

        return slots;
    }

    // =====================================================
    // Validate generated domain
    // =====================================================

    private static void validateDomain(
            Activity activity,
            List<ActivityOption> options,
            List<Teacher> allTeachers,
            List<Room> rooms) {

        check(
                options != null,
                "Null domain for activity: " + activity
        );

        List<Teacher> eligibleTeachers =
                activity.getType() == ActivityType.THEORY
                        ? activity.getCourseOffering()
                        .getTheoryTeachers()
                        : activity.getCourseOffering()
                        .getPracticalTeachers();

        RoomType requiredRoomType =
                activity.getType() == ActivityType.THEORY
                        ? RoomType.LECTURE_HALL
                        : RoomType.LAB;

        List<Room> eligibleRooms =
                new ArrayList<>();

        for (Room room : rooms) {

            if (room.getType() == requiredRoomType) {
                eligibleRooms.add(room);
            }
        }

        int expected = calculateExpectedDomainSize(
                activity,
                eligibleTeachers,
                eligibleRooms
        );

        check(
                options.size() == expected,
                "Unexpected domain size for " + activity
                        + ". Expected " + expected
                        + ", found " + options.size()
        );

        for (ActivityOption option : options) {

            check(
                    eligibleTeachers.contains(option.getTeacher()),
                    "Ineligible teacher in domain: " + activity
            );

            check(
                    allTeachers.contains(option.getTeacher()),
                    "Teacher missing from problem data"
            );

            check(
                    option.getRoom().getType() == requiredRoomType,
                    "Wrong room type in domain: " + activity
            );

            check(
                    eligibleRooms.contains(option.getRoom()),
                    "Room missing from problem data"
            );

            check(
                    option.getStartPeriod()
                            + activity.getDuration()
                            <= PERIOD_COUNT,
                    "Activity exceeds daily time boundary"
            );

            for (int period = option.getStartPeriod();
                 period < option.getStartPeriod()
                         + activity.getDuration();
                 period++) {

                TimeSlot slot =
                        new TimeSlot(
                                option.getDay(),
                                period
                        );

                check(
                        option.getTeacher().isAvailable(slot),
                        "Teacher unavailable in generated domain"
                );

                check(
                        option.getRoom().isAvailable(slot),
                        "Room unavailable in generated domain"
                );
            }
        }
    }

    // =====================================================
    // Calculate expected domain size using real availability
    // =====================================================

    private static int calculateExpectedDomainSize(
            Activity activity,
            List<Teacher> eligibleTeachers,
            List<Room> eligibleRooms) {

        int expected = 0;

        int duration = activity.getDuration();

        for (Teacher teacher : eligibleTeachers) {

            for (Room room : eligibleRooms) {

                for (DayOfWeek day : DayOfWeek.values()) {

                    for (int start = 0;
                         start + duration <= PERIOD_COUNT;
                         start++) {

                        boolean valid = true;

                        for (int period = start;
                             period < start + duration;
                             period++) {

                            TimeSlot slot =
                                    new TimeSlot(day, period);

                            if (!teacher.isAvailable(slot)
                                    || !room.isAvailable(slot)) {

                                valid = false;
                                break;
                            }
                        }

                        if (valid) {
                            expected++;
                        }
                    }
                }
            }
        }

        return expected;
    }

    // =====================================================
    // Validate final schedule
    // =====================================================

    private static void validateFinalSchedule(
            Schedule schedule,
            Map<Activity, List<ActivityOption>> domains,
            List<FixedActivity> fixedActivities) {

        List<ScheduledActivity> scheduledActivities =
                schedule.getActivities();

        SearchState state = new SearchState();

        ConstraintChecker checker =
                new ConstraintChecker();

        for (ScheduledActivity item : scheduledActivities) {

            Activity activity = item.getActivity();

            check(
                    domains.containsKey(activity),
                    "Unknown activity in final schedule"
            );

            check(
                    domains.get(activity).contains(item.getOption()),
                    "Scheduled option is outside original domain"
            );

            check(
                    item.getStartPeriod() + item.getDuration()
                            <= PERIOD_COUNT,
                    "Scheduled activity exceeds daily boundary"
            );

            check(
                    checker.isConsistent(item, state),
                    "Constraint violation: " + item
            );

            state.assign(item);
        }

        check(
                state.size() == scheduledActivities.size(),
                "Invalid final search state"
        );

        System.out.println("Hard constraints      : PASSED");
        System.out.println("Domain membership     : PASSED");
        System.out.println("Schedule completeness : PASSED");

        System.out.println();
        System.out.println("FINAL SCHEDULE");

        for (ScheduledActivity item : scheduledActivities) {
            System.out.println(item);
        }

        System.out.println();
        System.out.println("Validated assignments : " + state.size());
    }

    // =====================================================
    // Argument validation
    // =====================================================

    private static void validateArguments(String[] args) {

        if (args.length < 2 || args.length > 3) {

            throw new IllegalArgumentException(
                    "Usage: BenchmarkCase <courseCount> "
                            + "<groupCount> [constrained]"
            );
        }

        int courseCount;
        int groupCount;

        try {
            courseCount = Integer.parseInt(args[0]);
            groupCount = Integer.parseInt(args[1]);

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Course count and group count must be integers"
            );
        }

        check(
                courseCount >= MIN_COURSES
                        && courseCount <= MAX_COURSES,
                "Course count must be between "
                        + MIN_COURSES + " and " + MAX_COURSES
        );

        check(
                groupCount > 0,
                "Group count must be greater than zero"
        );

        if (args.length == 3
                && !args[2].equalsIgnoreCase("true")
                && !args[2].equalsIgnoreCase("false")) {

            throw new IllegalArgumentException(
                    "Constrained argument must be true or false"
            );
        }
    }

    // =====================================================
    // Console formatting
    // =====================================================

    private static void printHeader(String title) {

        System.out.println();
        System.out.println(
                "============================================================"
        );

        System.out.println(
                "                 " + title
        );

        System.out.println(
                "============================================================"
        );
    }

    private static void printSection(String title) {

        System.out.println();
        System.out.println(
                "---------------- " + title + " ----------------"
        );
    }

    private static void check(
            boolean condition,
            String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
