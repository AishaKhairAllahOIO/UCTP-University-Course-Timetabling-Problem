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
    public static void main(String[] args) {
        int courseCount = Integer.parseInt(args[0]);
        int groupCount = Integer.parseInt(args[1]);
        boolean constrained = args.length > 2
                && Boolean.parseBoolean(args[2]);
        final int periodCount = 9;
        long totalStart = System.nanoTime();
        Set<TimeSlot> available = new HashSet<>();
        for (DayOfWeek day : DayOfWeek.values())
            for (int p = 0; p < periodCount; p++) available.add(new TimeSlot(day, p));
        Cohort cohort = new Cohort(new AcademicYear(LocalDate.of(2026,9,1),
                LocalDate.of(2027,6,30)), AcademicLevel.FOURTH, Specialization.AI);
        for (int i = 1; i <= groupCount; i++) cohort.addGroup(new StudentGroup("G" + i));
        Curriculum curriculum = new Curriculum(cohort);
        Map<String, Teacher> teachers = new LinkedHashMap<>();
        List<Room> rooms = new ArrayList<>();
        // Only rooms observed in the source schedule; no group-room binding.
        for (String hall : new String[]{"1", "16", "22", "25"})
            rooms.add(new Room(hall, RoomType.LECTURE_HALL, available));
        for (String lab : new String[]{"F2","G2","L1","G1","H1","I1","E2","C1","D1","E1","F1","K2","H2","I2","J2","L2","K1","C2","D2"})
            rooms.add(new Room(lab, RoomType.LAB, available));

        add(curriculum, teachers, available, constrained,
                "خوارزميات البحث الذكية", "ISA",
                new String[]{"باسل الخطيب", "خالد عمر"},
                new String[]{"غفران كسحو", "أناستاسيا الحميري",
                        "محمد لؤي حنيش", "أحمد شحادة",
                        "محمد رحال", "أحمد عبود", "شيماء راجح"});

        if (courseCount >= 2)
            add(curriculum, teachers, available, constrained,
                    "نظم تشغيل 1", "OS1",
                    new String[]{"مثنى خضر"},
                    new String[]{"يوسف الرفاعي", "مصطفى لطف",
                            "شريف الحسامي", "روان القاسم",
                            "لؤي رسلان", "أحمد عبود"});

        if (courseCount >= 3)
            add(curriculum, teachers, available, constrained,
                    "شبكات عصبونية", "NN",
                    new String[]{"جورج كراز"},
                    new String[]{"مايا عساف", "رهام شعبان",
                            "إسماعيل كريان", "أمامه عوير",
                            "سارة شريفة", "سلمى شيخ الشباب",
                            "هناء الهوشان", "حودت قدور"});

        if (courseCount >= 4)
            add(curriculum, teachers, available, constrained,
                    "مترجمات", "COMP",
                    new String[]{"عمار النحاس"},
                    new String[]{"إسماعيل كريان", "منال شعبان",
                            "محمد مامو", "راما عمايري",
                            "جودت قدور", "تماضر جباوي"});

        if (courseCount >= 5)
            add(curriculum, teachers, available, constrained,
                    "هندسة برمجيات 1", "SE1",
                    new String[]{"سعيد أبو طراب"},
                    new String[]{"جود مراد", "أمينة برغش",
                            "سالي الجوالني", "محمد يوسف",
                            "مالك خلوصي", "رضوان علوش"});

        List<Cohort> cohorts = Arrays.asList(cohort);
        List<Teacher> allTeachers = new ArrayList<>(teachers.values());
        List<FixedActivity> fixed = new ArrayList<>();
        List<Activity> activities = new ActivityGenerator().generateActivities(cohorts);
        check(activities.size() == courseCount * (groupCount + 1), "Unexpected activity count");
        Map<Activity,List<ActivityOption>> domains = new DomainGenerator()
                .generateDomains(activities, allTeachers, rooms, fixed);
        for (Activity a : activities) {
            List<ActivityOption> options = domains.get(a);
            check(!options.isEmpty(), "Empty domain: " + a);
            List<Teacher> eligible = a.getType() == ActivityType.THEORY
                    ? a.getCourseOffering().getTheoryTeachers()
                    : a.getCourseOffering().getPracticalTeachers();
            Set<Teacher> seenTeachers = new HashSet<>();
            Set<Room> seenRooms = new HashSet<>();
            for (ActivityOption option : options) {
                check(eligible.contains(option.getTeacher()), "Ineligible teacher");
                check(option.getRoom().getType() == (a.getType() == ActivityType.THEORY
                        ? RoomType.LECTURE_HALL : RoomType.LAB), "Wrong room type");
                seenTeachers.add(option.getTeacher());
                seenRooms.add(option.getRoom());
            }
            int roomCount = a.getType() == ActivityType.THEORY ? 4 : 19;
            int expected = 5 * Math.max(0, periodCount - 1) * eligible.size() * roomCount;
            check(options.size() == expected, "Unexpected domain size: " + a);
            check(seenTeachers.size() == eligible.size() && seenRooms.size() == roomCount,
                    "Missing eligible resources: " + a);

        }
        SchedulingProblem problem = new SchedulingProblem(cohorts, fixed, allTeachers,
                rooms, activities, domains);
        System.out.println("Periods per day: " + periodCount);
        System.out.println("Case: " + courseCount + " courses, " + groupCount + " groups, " + activities.size() + " activities");
        System.out.println("Total domain values: " + domains.values().stream().mapToLong(List::size).sum());
        System.out.println("Search started");
        System.out.flush();
        SchedulingResult result = new BacktrackingSolver(problem).solve();
        System.out.println("Success: " + result.isSuccess());
        System.out.println("Visited: " + result.getVisitedStates());
        System.out.println("Tested: " + result.getTestedOptions());
        System.out.println("Rejected: " + result.getRejectedOptions());
        System.out.println("Backtracks: " + result.getBacktracks());
        System.out.println("Max depth: " + result.getMaximumDepth());
        System.out.println("Search time: " + result.getExecutionTime() + " ms");
        System.out.println("Total time: " + (System.nanoTime() - totalStart)/1_000_000 + " ms");
        check(result.isSuccess(), "No schedule found");
        Schedule schedule = result.getSchedules().get(0);
        check(schedule.getActivities().size() == activities.size(), "Incomplete schedule");
        SearchState state = new SearchState();
        ConstraintChecker checker = new ConstraintChecker();
        for (ScheduledActivity item : schedule.getActivities()) {
            check(checker.isConsistent(item, state), "Conflict: " + item);
            check(domains.get(item.getActivity()).contains(item.getOption()), "Outside domain");
            state.assign(item);
            System.out.println(item);
        }
        System.out.println("Validated assignments: " + state.size());
    }

    private static void add(
            Curriculum curriculum,
            Map<String, Teacher> teachers,
            Set<TimeSlot> available,
            boolean constrained,
            String name,
            String code,
            String[] theory,
            String[] practical) {
        List<Teacher> tt = new ArrayList<>();
        List<Teacher> pt = new ArrayList<>();
        for (String n : theory)
            tt.add(teachers.computeIfAbsent(
                    n, k -> new Teacher(k, available)));

        for (String n : practical)
            pt.add(teachers.computeIfAbsent(
                    n, k -> new Teacher(k, available)));
        curriculum.addCourseOffering(new CourseOffering(new Course(name, code), null, 1,
                2, 2, tt, pt));
    }
    private static Set<TimeSlot> teacherAvailability(
            String name,
            Set<TimeSlot> available,
            boolean constrained) {

        if (!constrained) {
            return available;
        }

        Set<TimeSlot> slots = new HashSet<>();

        // Theory teachers: Tuesday only
        if (name.equals("باسل الخطيب")
                || name.equals("خالد عمر")
                || name.equals("مثنى خضر")) {

            for (int p = 0; p < 4; p++) {
                slots.add(new TimeSlot(DayOfWeek.TUESDAY, p));
            }

            return slots;
        }

        // Shared practical teacher
        // and Operating Systems practical teachers
        if (name.equals("أحمد عبود")
                || name.equals("يوسف الرفاعي")
                || name.equals("مصطفى لطف")
                || name.equals("شريف الحسامي")
                || name.equals("روان القاسم")
                || name.equals("لؤي رسلان")) {

            slots.add(new TimeSlot(DayOfWeek.SUNDAY, 0));
            slots.add(new TimeSlot(DayOfWeek.SUNDAY, 1));

            return slots;
        }

        // Intelligent Search practical teachers
        slots.add(new TimeSlot(DayOfWeek.SUNDAY, 0));
        slots.add(new TimeSlot(DayOfWeek.SUNDAY, 1));

        slots.add(new TimeSlot(DayOfWeek.MONDAY, 0));
        slots.add(new TimeSlot(DayOfWeek.MONDAY, 1));

        return slots;
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
