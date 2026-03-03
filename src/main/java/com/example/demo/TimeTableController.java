package com.example.demo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;

@Controller
public class TimeTableController {

    // Lecture (morning) single-period slots (unique times used in weekly view)
    private static final List<String> MORNING_SLOTS = Arrays.asList("A1", "B1", "C1", "D1", "E1");

    // Lab blocks (two consecutive periods) named L1+L2, L3+L4, ...
    private static final List<String> LAB_SLOTS = Arrays.asList(
            "L1+L2", "L3+L4", "L5+L6", "L7+L8",
            "L9+L10", "L11+L12", "L13+L14", "L15+L16");

    // All semesters (till 2026)
    private static final List<String> SEMESTERS = Arrays.asList(
            "1st Sem (Fall 2022-2023)",
            "2nd Sem (Winter 2022-2023)",
            "3rd Sem (Fall 2023-2024)",
            "4th Sem (Winter 2023-2024)",
            "5th Sem (Fall 2024-2025)",
            "6th Sem (Winter 2024-2025)",
            "7th Sem (Fall 2025-2026)",
            "8th Sem (Winter 2025-2026)");

    // Semester -> subjects (first 6 semesters: 7 subjects each; 7th/8th reduced +
    // capstone/internship)
    private static final Map<String, List<String>> SEM_SUBJECTS = new LinkedHashMap<>();

    // Slot -> time periods list (lecture slots -> single-element list; lab slots ->
    // two-element list)
    private static final Map<String, List<String>> SLOT_TIME = new LinkedHashMap<>();

    // Slot -> venue
    private static final Map<String, String> SLOT_VENUE = new LinkedHashMap<>();

    // Lab slot -> preferred day placement (in-order across week)
    private static final Map<String, String> LAB_DAY_MAP = new LinkedHashMap<>();

    static {
        // Semester subjects
        SEM_SUBJECTS.put("1st Sem (Fall 2022-2023)", Arrays.asList(
                "Mathematics I", "Physics I", "Chemistry", "English Communication",
                "Engineering Graphics", "Basic Electrical", "Workshop"));
        SEM_SUBJECTS.put("2nd Sem (Winter 2022-2023)", Arrays.asList(
                "Mathematics II", "Programming in C", "Electronics",
                "Mechanics", "Environmental Studies", "Engineering Drawing", "Lab Work"));
        SEM_SUBJECTS.put("3rd Sem (Fall 2023-2024)", Arrays.asList(
                "Data Structures", "DBMS", "Digital Electronics",
                "Thermodynamics", "Discrete Mathematics", "Economics", "Signals & Systems"));
        SEM_SUBJECTS.put("4th Sem (Winter 2023-2024)", Arrays.asList(
                "Operating Systems", "Computer Networks", "Fluid Mechanics",
                "Probability & Statistics", "Microprocessors", "Materials Science", "Open Elective I"));
        SEM_SUBJECTS.put("5th Sem (Fall 2024-2025)", Arrays.asList(
                "Compiler Design", "VLSI Design", "Dynamics",
                "Machine Learning", "Professional Elective I", "Control Systems", "Numerical Methods"));
        SEM_SUBJECTS.put("6th Sem (Winter 2024-2025)", Arrays.asList(
                "Artificial Intelligence", "Embedded Systems", "Heat Transfer",
                "Software Engineering", "Professional Elective II", "Robotics", "Measurements & Instrumentation"));
        // 7th & 8th (reduced; include capstone/internship)
        SEM_SUBJECTS.put("7th Sem (Fall 2025-2026)", Arrays.asList(
                "Cloud Computing", "Control Systems Advanced", "Robotics Applications", "Capstone Project - Phase I"));
        SEM_SUBJECTS.put("8th Sem (Winter 2025-2026)", Arrays.asList(
                "Capstone Project - Phase II", "Industry Internship", "Elective Seminar"));

        // Lecture slot times (single period) - must match periods used in weekly view
        SLOT_TIME.put("A1", Collections.singletonList("8-9"));
        SLOT_VENUE.put("A1", "Room 101");

        SLOT_TIME.put("B1", Collections.singletonList("9-10"));
        SLOT_VENUE.put("B1", "Room 102");

        SLOT_TIME.put("C1", Collections.singletonList("10-11"));
        SLOT_VENUE.put("C1", "Room 103");

        SLOT_TIME.put("D1", Collections.singletonList("11-12"));
        SLOT_VENUE.put("D1", "Room 104");

        SLOT_TIME.put("E1", Collections.singletonList("12-1"));
        SLOT_VENUE.put("E1", "Room 105");

        // Lab slot blocks (two period times)
        SLOT_TIME.put("L1+L2", Arrays.asList("2-3", "3-4"));
        SLOT_VENUE.put("L1+L2", "Lab 201");

        SLOT_TIME.put("L3+L4", Arrays.asList("4-5", "5-6"));
        SLOT_VENUE.put("L3+L4", "Lab 202");

        SLOT_TIME.put("L5+L6", Arrays.asList("10-11", "11-12"));
        SLOT_VENUE.put("L5+L6", "Lab 203");

        SLOT_TIME.put("L7+L8", Arrays.asList("8-9", "9-10"));
        SLOT_VENUE.put("L7+L8", "Lab 204");

        SLOT_TIME.put("L9+L10", Arrays.asList("2-3", "3-4"));
        SLOT_VENUE.put("L9+L10", "Lab 205");

        SLOT_TIME.put("L11+L12", Arrays.asList("4-5", "5-6"));
        SLOT_VENUE.put("L11+L12", "Lab 206");

        SLOT_TIME.put("L13+L14", Arrays.asList("10-11", "11-12"));
        SLOT_VENUE.put("L13+L14", "Lab 207");

        SLOT_TIME.put("L15+L16", Arrays.asList("8-9", "9-10"));
        SLOT_VENUE.put("L15+L16", "Lab 208");

        // Lab day placement order (in-order across the week)
        LAB_DAY_MAP.put("L1+L2", "Monday");
        LAB_DAY_MAP.put("L3+L4", "Monday");
        LAB_DAY_MAP.put("L5+L6", "Tuesday");
        LAB_DAY_MAP.put("L7+L8", "Tuesday");
        LAB_DAY_MAP.put("L9+L10", "Wednesday");
        LAB_DAY_MAP.put("L11+L12", "Wednesday");
        LAB_DAY_MAP.put("L13+L14", "Thursday");
        LAB_DAY_MAP.put("L15+L16", "Thursday");
    }

    // ---- Home (select semester) ----
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("semesters", SEMESTERS);
        return "index";
    }

    // ---- Subjects for a semester ----
    @PostMapping("/subjects")
    public String subjects(@RequestParam("semester") String semester, Model model) {
        List<String> subjects = SEM_SUBJECTS.getOrDefault(semester, Collections.emptyList());
        model.addAttribute("semester", semester);
        model.addAttribute("subjects", subjects);
        return "subjects";
    }

    // ---- Slots GET redirect to home to avoid 405 ----
    @GetMapping("/slots")
    public String slotsRedirect() {
        return "redirect:/";
    }

    // ---- ENHANCED: Slots selection page showing ALL slots with clash info ----
    @PostMapping("/slots")
    public String slots(@RequestParam("subject") String subject,
            HttpSession session,
            Model model) {

        // Collect already booked slots from session
        Map<String, String[]> timetable = (Map<String, String[]>) session.getAttribute("timetable");
        if (timetable == null)
            timetable = new LinkedHashMap<>();

        Set<String> bookedLectureSlots = new HashSet<>();
        Set<String> bookedLabSlots = new HashSet<>();
        Map<String, String> slotToSubjectMap = new HashMap<>(); // Track which subject booked each slot

        for (Map.Entry<String, String[]> entry : timetable.entrySet()) {
            String existingSubject = entry.getKey();
            String[] slots = entry.getValue();
            if (slots != null) {
                if (slots[0] != null) {
                    bookedLectureSlots.add(slots[0]);
                    slotToSubjectMap.put(slots[0], existingSubject);
                }
                if (slots.length > 1 && slots[1] != null) {
                    bookedLabSlots.add(slots[1]);
                    slotToSubjectMap.put(slots[1], existingSubject);
                }
            }
        }

        // Create labels for ALL slots with availability status
        Map<String, String> allLectureLabels = new LinkedHashMap<>();
        Map<String, String> allLabLabels = new LinkedHashMap<>();

        // Enhanced lecture slot labels with clash info
        for (String slot : MORNING_SLOTS) {
            List<String> times = SLOT_TIME.getOrDefault(slot, Collections.singletonList("TBD"));
            String time = times.get(0);
            String venue = SLOT_VENUE.getOrDefault(slot, "");

            if (bookedLectureSlots.contains(slot)) {
                String bookedBy = slotToSubjectMap.get(slot);
                allLectureLabels.put(slot, slot + " (" + time + " - " + venue + ") - ALREADY BOOKED by " + bookedBy);
            } else {
                allLectureLabels.put(slot, slot + " (" + time + " - " + venue + ") - AVAILABLE");
            }
        }

        // Enhanced lab slot labels with clash info
        for (String slot : LAB_SLOTS) {
            List<String> times = SLOT_TIME.getOrDefault(slot, Arrays.asList("TBD", "TBD"));
            String day = LAB_DAY_MAP.getOrDefault(slot, "TBD");
            String venue = SLOT_VENUE.getOrDefault(slot, "");
            String timesText = String.join(" & ", times);

            if (bookedLabSlots.contains(slot)) {
                String bookedBy = slotToSubjectMap.get(slot);
                allLabLabels.put(slot,
                        slot + " (" + day + " " + timesText + " - " + venue + ") - ALREADY BOOKED by " + bookedBy);
            } else {
                allLabLabels.put(slot, slot + " (" + day + " " + timesText + " - " + venue + ") - AVAILABLE");
            }
        }

        model.addAttribute("subject", subject);
        model.addAttribute("lectureOptions", MORNING_SLOTS); // Show ALL lecture slots
        model.addAttribute("lectureLabels", allLectureLabels);
        model.addAttribute("labOptions", LAB_SLOTS); // Show ALL lab slots
        model.addAttribute("labLabels", allLabLabels);
        model.addAttribute("bookedLectureSlots", bookedLectureSlots);
        model.addAttribute("bookedLabSlots", bookedLabSlots);
        model.addAttribute("slotToSubjectMap", slotToSubjectMap);

        return "slots";
    }

    // ---- ENHANCED: Add chosen slots with detailed clash detection ----
    @PostMapping("/addToTimetable")
    public String addToTimetable(@RequestParam("subject") String subject,
            @RequestParam("lectureSlot") String lectureSlot,
            @RequestParam("labSlot") String labSlot,
            HttpSession session,
            Model model) {

        // Basic validation
        if (!MORNING_SLOTS.contains(lectureSlot) || !LAB_SLOTS.contains(labSlot)) {
            model.addAttribute("error", "Invalid slot selection. Please select valid slots.");
            return slots(subject, session, model);
        }

        Map<String, String[]> timetable = (Map<String, String[]>) session.getAttribute("timetable");
        if (timetable == null) {
            timetable = new LinkedHashMap<>();
            session.setAttribute("timetable", timetable);
        }

        // Enhanced clash detection with specific messages
        String clashSubject = null;
        String clashType = null;
        String clashSlot = null;

        for (Map.Entry<String, String[]> entry : timetable.entrySet()) {
            String existingSubject = entry.getKey();
            String[] existingSlots = entry.getValue();

            if (existingSlots != null) {
                if (lectureSlot.equals(existingSlots[0])) {
                    clashSubject = existingSubject;
                    clashType = "Lecture";
                    clashSlot = lectureSlot;
                    break;
                }
                if (labSlot.equals(existingSlots[1])) {
                    clashSubject = existingSubject;
                    clashType = "Lab";
                    clashSlot = labSlot;
                    break;
                }
            }
        }

        if (clashSubject != null) {
            String errorMessage = String.format(
                    "TIMETABLE CLASH ERROR: The %s slot '%s' is already booked by '%s'. Please choose a different slot.",
                    clashType, clashSlot, clashSubject);
            model.addAttribute("error", errorMessage);
            return slots(subject, session, model);
        }

        // Store selection if no clashes
        timetable.put(subject, new String[] { lectureSlot, labSlot });
        session.setAttribute("timetable", timetable);

        return "redirect:/timetable";
    }

    // ---- AJAX endpoint for real-time clash checking ----
    @PostMapping("/checkClash")
    @ResponseBody
    public Map<String, Object> checkClash(@RequestParam String lectureSlot,
            @RequestParam String labSlot,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        Map<String, String[]> timetable = (Map<String, String[]>) session.getAttribute("timetable");

        if (timetable != null) {
            for (Map.Entry<String, String[]> entry : timetable.entrySet()) {
                String existingSubject = entry.getKey();
                String[] existingSlots = entry.getValue();

                if (lectureSlot != null && !lectureSlot.isEmpty() && lectureSlot.equals(existingSlots[0])) {
                    response.put("hasClash", true);
                    response.put("clashType", "lecture");
                    response.put("clashSubject", existingSubject);
                    response.put("clashSlot", lectureSlot);
                    response.put("message",
                            "Lecture slot '" + lectureSlot + "' is already booked by '" + existingSubject + "'");
                    return response;
                }
                if (labSlot != null && !labSlot.isEmpty() && labSlot.equals(existingSlots[1])) {
                    response.put("hasClash", true);
                    response.put("clashType", "lab");
                    response.put("clashSubject", existingSubject);
                    response.put("clashSlot", labSlot);
                    response.put("message",
                            "Lab slot '" + labSlot + "' is already booked by '" + existingSubject + "'");
                    return response;
                }
            }
        }

        response.put("hasClash", false);
        response.put("message", "No timetable clashes detected");
        return response;
    }

    // ---- Remove a subject from timetable ----
    @PostMapping("/removeSubject")
    public String removeSubject(@RequestParam String subject, HttpSession session) {
        Map<String, String[]> timetable = (Map<String, String[]>) session.getAttribute("timetable");
        if (timetable != null) {
            timetable.remove(subject);
            session.setAttribute("timetable", timetable);
        }
        return "redirect:/timetable";
    }

    // ---- Show current selections page ----
    @GetMapping("/timetable")
    public String showSelections(HttpSession session, Model model) {
        Map<String, String[]> timetable = (Map<String, String[]>) session.getAttribute("timetable");
        if (timetable == null)
            timetable = new LinkedHashMap<>();

        Map<String, String[]> displayMap = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : timetable.entrySet()) {
            String sub = entry.getKey();
            String lec = entry.getValue()[0];
            String lb = entry.getValue()[1];

            String lecTime = SLOT_TIME.getOrDefault(lec, Collections.singletonList("TBD")).get(0);
            String lecVenue = SLOT_VENUE.getOrDefault(lec, "");
            String lecLabel = lec + " (" + lecTime + " - " + lecVenue + ")";

            List<String> labTimes = SLOT_TIME.getOrDefault(lb, Arrays.asList("TBD", "TBD"));
            String labVenue = SLOT_VENUE.getOrDefault(lb, "");
            String labDay = LAB_DAY_MAP.getOrDefault(lb, "TBD");
            String labLabel = lb + " (" + labDay + " " + String.join(" & ", labTimes) + " - " + labVenue + ")";

            displayMap.put(sub, new String[] { lecLabel, labLabel });
        }

        model.addAttribute("timetable", displayMap);
        return "timetable";
    }

    // ---- Generate weekly timetable view ----
    @GetMapping("/generateTimetable")
    public String generateTimetable(HttpSession session, Model model) {
        Map<String, String[]> selections = (Map<String, String[]>) session.getAttribute("timetable");
        if (selections == null)
            selections = new LinkedHashMap<>();

        List<String> days = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
        List<String> periods = Arrays.asList("8-9", "9-10", "10-11", "11-12", "12-1", "2-3", "3-4", "4-5", "5-6");

        Map<String, Map<String, String>> weekly = new LinkedHashMap<>();
        for (String d : days) {
            Map<String, String> p = new LinkedHashMap<>();
            for (String per : periods)
                p.put(per, "-");
            weekly.put(d, p);
        }

        for (Map.Entry<String, String[]> e : selections.entrySet()) {
            String subject = e.getKey();
            String lecSlot = e.getValue()[0];
            String labSlot = e.getValue()[1];

            // Place 3 lectures at different times across week
            if (lecSlot != null && SLOT_TIME.containsKey(lecSlot)) {
                String lecVenue = SLOT_VENUE.getOrDefault(lecSlot, "");
                String lecDisplay = subject + " (" + lecSlot + ") @ " + lecVenue;

                List<String> shuffledDays = new ArrayList<>(days);
                Collections.shuffle(shuffledDays);

                List<String> allLectureTimes = new ArrayList<>();
                for (String slot : MORNING_SLOTS) {
                    allLectureTimes.addAll(SLOT_TIME.get(slot));
                }

                int lecturesPlaced = 0;
                int timeIndex = 0;

                for (String day : shuffledDays) {
                    if (lecturesPlaced >= 3)
                        break;

                    while (timeIndex < allLectureTimes.size()) {
                        String period = allLectureTimes.get(timeIndex++);
                        if (weekly.get(day).get(period).equals("-")) {
                            weekly.get(day).put(period, lecDisplay);
                            lecturesPlaced++;
                            break;
                        }
                    }
                }
            }

            // Place lab block at the selected slot
            if (labSlot != null && SLOT_TIME.containsKey(labSlot)) {
                List<String> labTimes = SLOT_TIME.get(labSlot);
                String labVenue = SLOT_VENUE.getOrDefault(labSlot, "");
                String labDisplay = "[LAB] " + subject + " (" + labSlot + ") @ " + labVenue;
                String labDay = LAB_DAY_MAP.getOrDefault(labSlot, "Monday");

                boolean placed = true;
                for (String t : labTimes) {
                    if (!weekly.get(labDay).containsKey(t) || !weekly.get(labDay).get(t).equals("-")) {
                        placed = false;
                        break;
                    }
                }

                if (placed) {
                    for (String t : labTimes)
                        weekly.get(labDay).put(t, labDisplay);
                } else {
                    outer: for (String d : days) {
                        boolean ok = true;
                        for (String t : labTimes) {
                            if (!weekly.get(d).containsKey(t) || !weekly.get(d).get(t).equals("-")) {
                                ok = false;
                                break;
                            }
                        }
                        if (ok) {
                            for (String t : labTimes)
                                weekly.get(d).put(t, labDisplay);
                            break outer;
                        }
                    }
                }
            }
        }

        model.addAttribute("days", days);
        model.addAttribute("periods", periods);
        model.addAttribute("weeklySchedule", weekly);
        model.addAttribute("course", "Generated Timetable");
        return "weeklyTimetable";
    }

    // ---- Clear entire timetable ----
    @PostMapping("/clearTimetable")
    public String clearTimetable(HttpSession session) {
        session.removeAttribute("timetable");
        return "redirect:/timetable";
    }
}