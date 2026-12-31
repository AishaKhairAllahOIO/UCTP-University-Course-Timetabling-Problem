package test;

import generator.ActivityGenerator;
import generator.DomainGenerator;
import model.*;
import problem.SchedulingProblem;
import result.SchedulingResult;
import search.BacktrackingSolver;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** Reads editable input files, then runs the existing phase-one solver. */
public class InputScheduleRunner {
    private final Set<TimeSlot> week = new LinkedHashSet<>();
    private final Map<String, Teacher> teachers = new LinkedHashMap<>();
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<String, Cohort> cohorts = new LinkedHashMap<>();
    private final Map<String, Curriculum> curricula = new LinkedHashMap<>();
    private final Set<String> courseCodes = new HashSet<>();
    private final Set<String> courseNames = new HashSet<>();
    private final AcademicYear year = new AcademicYear(LocalDate.of(2026,9,1), LocalDate.of(2027,6,30));
    private static final String[] DAYS = {"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس"};

    public InputScheduleRunner() {
        for (DayOfWeek day : DayOfWeek.values())
            for (int p=0;p<9;p++) week.add(new TimeSlot(day,p));
    }
    private interface RowHandler { void accept(String[] row); }
    private void read(Path file, String header, int count, RowHandler handler) throws IOException {
        List<String> lines=Files.readAllLines(file,StandardCharsets.UTF_8);
        if(lines.isEmpty() || !lines.get(0).replace("\uFEFF", "").trim().equals(header))
            throw new IllegalArgumentException(file+": invalid header, expected "+header);
        for(int i=1;i<lines.size();i++) {
            String line=lines.get(i).trim();
            if(line.isEmpty() || line.startsWith("#")) continue;
            try {
                String[] cells=line.split(";",-1);
                if(cells.length!=count) throw new IllegalArgumentException("expected "+count+" columns");
                for(int j=0;j<cells.length;j++) {
                    cells[j]=cells[j].trim();
                    if(cells[j].isEmpty()) throw new IllegalArgumentException("empty column "+(j+1));
                }
                handler.accept(cells);
            } catch(RuntimeException e) {
                throw new IllegalArgumentException(file+":"+(i+1)+": "+e.getMessage(),e);
            }
        }
    }
    private String key(String level,String spec) { return AcademicLevel.valueOf(level)+":"+Specialization.valueOf(spec); }
    private int number(String s) { return Integer.parseInt(s); }
    private Teacher teacher(String name) { return teachers.computeIfAbsent(name,n->new Teacher(n,week)); }
    private List<Teacher> people(String names) {
        List<Teacher> list=new ArrayList<>();
        for(String name:names.split("\\|",-1)) {
            name=name.trim();
            if(name.isEmpty()) throw new IllegalArgumentException("empty teacher name");
            list.add(teacher(name));
        }
        return list;
    }
    private int period(String time) {
        String[] parts=time.split(":",-1);
        if(parts.length!=2 || !parts[1].equals("30")) throw new IllegalArgumentException("time must be HH:30");
        int hour=number(parts[0]);
        if(hour<8 || hour>16) throw new IllegalArgumentException("start must be 08:30 to 16:30");
        return hour-8;
    }
    public SchedulingProblem load(Path dir) throws IOException {
        read(dir.resolve("cohorts.csv"),"level;specialization;groups",3,r->{
            String k=key(r[0],r[1]); int count=number(r[2]);
            if(count<1 || cohorts.containsKey(k)) throw new IllegalArgumentException("duplicate cohort or invalid group count: "+k);
            Cohort c=new Cohort(year,AcademicLevel.valueOf(r[0]),Specialization.valueOf(r[1]));
            for(int i=1;i<=count;i++) c.addGroup(new StudentGroup("G"+i));
            cohorts.put(k,c); curricula.put(k,new Curriculum(c));
        });
        read(dir.resolve("rooms.csv"),"name;type",2,r->{
            if(rooms.putIfAbsent(r[0],new Room(r[0],RoomType.valueOf(r[1]),week))!=null)
                throw new IllegalArgumentException("duplicate room: "+r[0]);
        });
        read(dir.resolve("courses.csv"),"level;specialization;code;name;theoryDuration;practicalDuration;theoryTeachers;practicalTeachers",8,r->{
            String k=key(r[0],r[1]); Curriculum curriculum=curricula.get(k);
            if(curriculum==null) throw new IllegalArgumentException("unknown cohort: "+k);
            if(courseCodes.contains(r[2]) || courseNames.contains(r[3])) throw new IllegalArgumentException("duplicate course code or name: "+r[2]);
            CourseOffering offering=new CourseOffering(new Course(r[3],r[2]),null,1,number(r[4]),number(r[5]),people(r[6]),people(r[7]));
            curriculum.addCourseOffering(offering); courseCodes.add(r[2]); courseNames.add(r[3]);
        });
        if(cohorts.isEmpty() || rooms.isEmpty() || courseCodes.isEmpty()) throw new IllegalArgumentException("cohorts, rooms and courses must not be empty");
        for(Map.Entry<String,Curriculum> entry:curricula.entrySet())
            if(entry.getValue().getCourseOfferings().isEmpty()) throw new IllegalArgumentException("cohort has no courses: "+entry.getKey());
        List<FixedActivity> fixed=new ArrayList<>();
        read(dir.resolve("busy.csv"),"day;start;duration;teacher;room",5,r->{
            Room room=rooms.get(r[4]); if(room==null) throw new IllegalArgumentException("unknown room: "+r[4]);
            fixed.add(new FixedActivity(DayOfWeek.valueOf(r[0]),period(r[1]),number(r[2]),teacher(r[3]),room));
        });
        List<Cohort> cs=new ArrayList<>(cohorts.values());
        List<Teacher> ts=new ArrayList<>(teachers.values()); List<Room> rs=new ArrayList<>(rooms.values());
        List<Activity> activities=new ActivityGenerator().generateActivities(cs);
        Map<Activity,List<ActivityOption>> domains=new DomainGenerator().generateDomains(activities,ts,rs,fixed);
        return new SchedulingProblem(cs,fixed,ts,rs,activities,domains);
    }
    private static void check(boolean ok,String message){if(!ok) throw new IllegalStateException(message);}
    private static void validate(SchedulingProblem p,SchedulingResult r) {
        check(r.isSuccess(),"Expected solution"); check(r.getSchedules().size()==p.getCohorts().size(),"Cohort count");
        List<ScheduledActivity> all=new ArrayList<>(); Set<Activity> seen=new HashSet<>();
        for(Schedule s:r.getSchedules()) for(ScheduledActivity a:s.getActivities()) {
            check(seen.add(a.getActivity()),"Duplicate activity");
            check(p.getDomain(a.getActivity()).contains(a.getOption()),"Outside domain");
            check(a.getEndPeriod()<=9,"Outside day");
            check(a.getRoom().getType()==(a.getActivity().getType()==ActivityType.THEORY?RoomType.LECTURE_HALL:RoomType.LAB),"Room type");
            for(int t=a.getStartPeriod();t<a.getEndPeriod();t++) {
                TimeSlot slot=new TimeSlot(a.getDay(),t);
                check(a.getTeacher().isAvailable(slot)&&a.getRoom().isAvailable(slot),"Availability");
            }
            for(FixedActivity f:p.getFixedActivities()) if(f.getDay()==a.getDay()&&overlap(a.getStartPeriod(),a.getEndPeriod(),f.getStartPeriod(),f.getEndPeriod()))
                check(a.getTeacher()!=f.getTeacher()&&a.getRoom()!=f.getRoom(),"Fixed conflict");
            for(ScheduledActivity b:all) if(a.getDay()==b.getDay()&&overlap(a.getStartPeriod(),a.getEndPeriod(),b.getStartPeriod(),b.getEndPeriod())) {
                check(a.getTeacher()!=b.getTeacher()&&a.getRoom()!=b.getRoom(),"Resource overlap");
                Activity x=a.getActivity(),y=b.getActivity();
                Cohort cx=x.getCourseOffering().getCurriculum().getCohort(),cy=y.getCourseOffering().getCurriculum().getCohort();
                if(cx==cy) check(x.getType()!=ActivityType.THEORY&&y.getType()!=ActivityType.THEORY&&x.getGroup()!=y.getGroup(),"Student overlap");
            }
            all.add(a);
        }
        check(seen.size()==p.getActivities().size(),"Missing activity");
    }
    private static boolean overlap(int a,int b,int c,int d){return a<d&&c<b;}
    static String time(int p){int m=8*60+30+p*60;return String.format("%02d:%02d",m/60,m%60);}
    public static void main(String[] args) throws Exception {
        Path input=Paths.get(args.length>0?args[0]:"data");
        Path output=Paths.get(args.length>1?args[1]:"results/input-schedule.txt");
        SchedulingProblem problem=new InputScheduleRunner().load(input);
        long domains=problem.getDomains().values().stream().mapToLong(List::size).sum();
        System.out.println("Cohorts: "+problem.getCohorts().size()+", Activities: "+problem.getActivities().size()+", Domains: "+domains);
        for(Activity a:problem.getActivities()) if(problem.getDomain(a).isEmpty()) System.out.println("Empty domain: "+a);
        SchedulingResult result=new BacktrackingSolver(problem).solve();
        List<String> lines=new ArrayList<>();
        lines.add("Success: "+result.isSuccess()); lines.add("Visited: "+result.getVisitedStates());
        lines.add("Tested: "+result.getTestedOptions()); lines.add("Rejected: "+result.getRejectedOptions());
        lines.add("Backtracks: "+result.getBacktracks()); lines.add("Time ms: "+result.getExecutionTime());
        if(result.isSuccess()) {
            validate(problem,result);
            for(Schedule schedule:result.getSchedules()) {
                lines.add("\n"+schedule.getCohort().getAcademicLevel()+" "+schedule.getCohort().getSpecialization());
                List<ScheduledActivity> sorted=new ArrayList<>(schedule.getActivities());
                sorted.sort(Comparator.comparing(ScheduledActivity::getDay).thenComparingInt(ScheduledActivity::getStartPeriod));
                for(ScheduledActivity a:sorted) lines.add(String.join(" | ",DAYS[a.getDay().ordinal()],time(a.getStartPeriod())+"-"+time(a.getEndPeriod()),a.getActivity().getCourseOffering().getCourse().getName(),a.getActivity().getType().toString(),a.getActivity().getGroup()==null?"كل الدفعة":a.getActivity().getGroup().getName(),a.getTeacher().getName(),a.getRoom().getName()));
            }
        } else lines.add("No complete schedule found.");
        if(output.toAbsolutePath().getParent()!=null) Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output,lines,StandardCharsets.UTF_8);
        System.out.println(String.join("\n",lines.subList(0,Math.min(6,lines.size()))));
        System.out.println("Output: "+output);
    }
}
