package com.example.adminpanelapp;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.adminpanelapp.api.ApiClient;
import com.example.adminpanelapp.dto.CreateScheduleRequest;
import com.example.adminpanelapp.dto.ScheduleSlotResponse;
import com.example.adminpanelapp.session.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InstructorCalendarActivity extends AppCompatActivity {

    private TextView tvMonth, tvSelectedDate;
    private ImageView btnPrevMonth, btnNextMonth, btnAddSlot;
    private RecyclerView rvCalendarGrid, rvSlots;
    private View overlaySlot, dimView;
    private Button btnCancelTop, btnSave, btnDelete;
    private TextView tvEditorTitle;
    private EditText etDate, etStart, etEnd;
    private final Calendar shownMonth = Calendar.getInstance();     // какой месяц показываем
    private final Calendar selectedDate = Calendar.getInstance();   // выбранная дата

    private final List<CalendarDayAdapter.CalendarDay> calendarCells = new ArrayList<>();
    private CalendarDayAdapter calendarAdapter;

    private final List<Slot> visibleSlots = new ArrayList<>();
    private SlotAdapter slotAdapter;
    // тестовые слоты по датам


    // режим оверлэя
    private boolean isEditMode = false;
    private int editingPosition = -1;
    private ImageView navStudents, navProfile;

    private Long editingSlotId = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_instructor_calendar);
        navProfile = findViewById(R.id.navProfile_instructorCalendar);
        navStudents = findViewById(R.id.navStudents_instructorCalendar);

        //перейти в список студентов
        navStudents.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorStudentListActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });
        //перейти в профиль
        navProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, InstructorProfileActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });


        bindViews();
        //Удаление сушествуешего слота
        btnDelete.setOnClickListener(v -> {
            confirmDelete();
        });



        setupCalendarGrid();
        setupSlotsList();
        setupClicks();

        // стартовое состояние
        normalizeToDayStart(selectedDate);
        normalizeToMonthStart(shownMonth);

        //renderMonth();
        //renderSelectedDateAndSlots();
        renderMonth();
        renderSelectedDateTitleOnly();
        loadSlotsForSelectedDate();

    }
    private void bindViews() {
        tvMonth = findViewById(R.id.tvMonth_instructorCalendar);
        tvSelectedDate = findViewById(R.id.tvSelectedDate_instructorCalendar);

        btnPrevMonth = findViewById(R.id.btnPrevMonth_instructorCalendar);
        btnNextMonth = findViewById(R.id.btnNextMonth_instructorCalendar);
        btnAddSlot = findViewById(R.id.btnAddSlot_instructorCalendar);
        btnDelete = findViewById(R.id.btnDelete_instructorCalendar);

        rvCalendarGrid = findViewById(R.id.rvCalendarGrid_instructorCalendar);
        rvSlots = findViewById(R.id.rvSlots_instructorCalendar);

        overlaySlot = findViewById(R.id.overlaySlot_instructorCalendar);
        dimView = findViewById(R.id.dimView_instructorCalendar);

        btnCancelTop = findViewById(R.id.btnCancel_instructorCalendar);
        btnSave = findViewById(R.id.btnSave_instructorCalendar);
        tvEditorTitle = findViewById(R.id.tvEditorTitle_instructorCalendar);
        etDate = findViewById(R.id.etDate_instructorCalendar);
        etStart = findViewById(R.id.etStart_instructorCalendar);
        etEnd = findViewById(R.id.etEnd_instructorCalendar);
    }

    private void setupCalendarGrid() {
        rvCalendarGrid.setLayoutManager(new GridLayoutManager(this, 7));
        calendarAdapter = new CalendarDayAdapter(calendarCells, day -> {
            if (day.dayOfMonth == 0) return;

            selectedDate.setTimeInMillis(shownMonth.getTimeInMillis());
            selectedDate.set(Calendar.DAY_OF_MONTH, day.dayOfMonth);
            normalizeToDayStart(selectedDate);

            renderMonth();
            renderSelectedDateTitleOnly();
            loadSlotsForSelectedDate();
        });

        rvCalendarGrid.setAdapter(calendarAdapter);
    }

    private void setupSlotsList() {
        rvSlots.setLayoutManager(new LinearLayoutManager(this));
        slotAdapter = new SlotAdapter(visibleSlots, (slot, position) -> openOverlayEdit(slot, position));
        rvSlots.setAdapter(slotAdapter);
    }
    private void setupClicks() {
        btnPrevMonth.setOnClickListener(v -> {
            shownMonth.add(Calendar.MONTH, -1);
            normalizeToMonthStart(shownMonth);

            clampSelectedToShownMonth();

            renderMonth();
            renderSelectedDateTitleOnly();
            loadSlotsForSelectedDate();
        });


        btnNextMonth.setOnClickListener(v -> {
            shownMonth.add(Calendar.MONTH, 1);
            normalizeToMonthStart(shownMonth);

            clampSelectedToShownMonth();

            renderMonth();
            renderSelectedDateTitleOnly();
            loadSlotsForSelectedDate();

        });
        btnAddSlot.setOnClickListener(v -> openOverlayCreate());

        btnCancelTop.setOnClickListener(v -> closeOverlay());
        dimView.setOnClickListener(v -> closeOverlay());

        etStart.setOnClickListener(v -> openTimePicker());
        btnSave.setOnClickListener(v -> onSaveSlot());
    }
    private void renderMonth() {
        tvMonth.setText(monthTitle(shownMonth));

        calendarCells.clear();
        calendarCells.addAll(buildMonthCells(shownMonth, selectedDate));
        calendarAdapter.notifyDataSetChanged();
    }
    /*
    private void renderSelectedDateAndSlots() {
        String key = formatDate(selectedDate);
        tvSelectedDate.setText(key);

        visibleSlots.clear();
        ArrayList<Slot> list = slotsByDate.get(key);
        if (list != null) visibleSlots.addAll(list);

        slotAdapter.notifyDataSetChanged();
    }*/
    private void renderSelectedDateTitleOnly() {
        tvSelectedDate.setText(formatDate(selectedDate));
    }

    private void openOverlayCreate() {
        isEditMode = false;
        editingPosition = -1;
        editingSlotId = null;

        tvEditorTitle.setText("Новый слот");
        etDate.setText(formatDate(selectedDate));
        etStart.setText("10:00");
        etEnd.setText(calcEndTime("10:00"));
        btnDelete.setVisibility(View.GONE);

        overlaySlot.setVisibility(View.VISIBLE);
    }

    private void openOverlayEdit(Slot slot, int position) {
        isEditMode = true;
        editingPosition = position;
        editingSlotId = slot.id;

        tvEditorTitle.setText("Редактирование");
        etDate.setText(slot.date);
        etStart.setText(slot.start);
        etEnd.setText(calcEndTime(slot.start));
        btnDelete.setVisibility(View.VISIBLE);

        overlaySlot.setVisibility(View.VISIBLE);
    }

    private void closeOverlay() {
        overlaySlot.setVisibility(View.GONE);
    }
    private void openTimePicker() {
        int[] hm = parseHM(etStart.getText().toString(), 10, 0);
        TimePickerDialog dlg = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String start = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    etStart.setText(start);
                    etEnd.setText(calcEndTime(start));
                },
                hm[0], hm[1], true
        );
        dlg.show();
    }
    private void onSaveSlot() {
        String uiDate = etDate.getText().toString().trim();   // dd.MM.yyyy
        String start = etStart.getText().toString().trim();
        String end = calcEndTime(start);

        if (uiDate.isEmpty() || start.isEmpty()) return;

        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        CreateScheduleRequest req = new CreateScheduleRequest(
                uiDateToIso(uiDate),
                start,
                end
        );

        if (!isEditMode || editingSlotId == null) {
            // CREATE
            ApiClient.getInstructorApi()
                    .createSlot("Bearer " + token, req)
                    .enqueue(new Callback<ScheduleSlotResponse>() {
                        @Override
                        public void onResponse(Call<ScheduleSlotResponse> call, Response<ScheduleSlotResponse> response) {
                            if (!response.isSuccessful()) {
                                Toast.makeText(InstructorCalendarActivity.this,
                                        "Не удалось создать слот: " + response.code(),
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            closeOverlay();
                            loadSlotsForSelectedDate();
                        }

                        @Override
                        public void onFailure(Call<ScheduleSlotResponse> call, Throwable t) {
                            Toast.makeText(InstructorCalendarActivity.this,
                                    "Ошибка сети: " + t.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            // UPDATE
            ApiClient.getInstructorApi()
                    .updateSlot("Bearer " + token, editingSlotId, req)
                    .enqueue(new Callback<ScheduleSlotResponse>() {
                        @Override
                        public void onResponse(Call<ScheduleSlotResponse> call, Response<ScheduleSlotResponse> response) {
                            if (!response.isSuccessful()) {
                                Toast.makeText(InstructorCalendarActivity.this,
                                        "Не удалось обновить слот: " + response.code(),
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            closeOverlay();
                            loadSlotsForSelectedDate();
                        }

                        @Override
                        public void onFailure(Call<ScheduleSlotResponse> call, Throwable t) {
                            Toast.makeText(InstructorCalendarActivity.this,
                                    "Ошибка сети: " + t.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }


    private void confirmDelete(){
        if (!isEditMode || editingSlotId == null) return;


        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Удалить слот?")

                .setPositiveButton("Удалить", (dialog, which) -> deleteSlot())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteSlot() {
        if (!isEditMode || editingSlotId == null) return;

        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        ApiClient.getInstructorApi()
                .deleteSlot("Bearer " + token, editingSlotId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (!response.isSuccessful()) {
                            Toast.makeText(InstructorCalendarActivity.this,
                                    "Не удалось удалить: " + response.code(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        closeOverlay();
                        loadSlotsForSelectedDate();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(InstructorCalendarActivity.this,
                                "Ошибка сети: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }





    private List<CalendarDayAdapter.CalendarDay> buildMonthCells(Calendar month, Calendar selected) {
        ArrayList<CalendarDayAdapter.CalendarDay> out = new ArrayList<>(42);

        Calendar temp = (Calendar) month.clone();
        int year = temp.get(Calendar.YEAR);
        int m = temp.get(Calendar.MONTH);

        // первый день месяца
        temp.set(Calendar.DAY_OF_MONTH, 1);

        // Calendar: SUNDAY=1 ... SATURDAY=7, нам надо ПН первым
        int dow = temp.get(Calendar.DAY_OF_WEEK); // 1..7
        int shift = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY); // 0..6

        int maxDay = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        // пустые до первого дня
        for (int i = 0; i < shift; i++) {
            out.add(new CalendarDayAdapter.CalendarDay(0, false));
        }
        // дни месяца
        for (int day = 1; day <= maxDay; day++) {
            boolean sel = isSameYMD(year, m, day, selected);
            out.add(new CalendarDayAdapter.CalendarDay(day, sel));
        }

        // добить до 42 ячеек
        while (out.size() < 42) {
            out.add(new CalendarDayAdapter.CalendarDay(0, false));
        }
        return out;
    }
    private boolean isSameYMD(int year, int month, int day, Calendar c) {
        return c.get(Calendar.YEAR) == year
                && c.get(Calendar.MONTH) == month
                && c.get(Calendar.DAY_OF_MONTH) == day;
    }
    private void clampSelectedToShownMonth() {
        if (selectedDate.get(Calendar.YEAR) != shownMonth.get(Calendar.YEAR)
                || selectedDate.get(Calendar.MONTH) != shownMonth.get(Calendar.MONTH)) {
            selectedDate.setTimeInMillis(shownMonth.getTimeInMillis());
            selectedDate.set(Calendar.DAY_OF_MONTH, 1);
            normalizeToDayStart(selectedDate);
        }
    }

    private String monthTitle(Calendar c) {
        String[] months = {"ЯНВАРЬ","ФЕВРАЛЬ","МАРТ","АПРЕЛЬ","МАЙ","ИЮНЬ","ИЮЛЬ","АВГУСТ","СЕНТЯБРЬ","ОКТЯБРЬ","НОЯБРЬ","ДЕКАБРЬ"};
        return months[c.get(Calendar.MONTH)];
    }
    private String formatDate(Calendar c) {
        int d = c.get(Calendar.DAY_OF_MONTH);
        int m = c.get(Calendar.MONTH) + 1;
        int y = c.get(Calendar.YEAR);
        return String.format(Locale.getDefault(), "%02d.%02d.%04d", d, m, y);
    }

    private void normalizeToMonthStart(Calendar c) {
        c.set(Calendar.DAY_OF_MONTH, 1);
        normalizeToDayStart(c);
    }
    private void normalizeToDayStart(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    private String calcEndTime(String start) {
        int[] hm = parseHM(start, 10, 0);
        int minutes = hm[0] * 60 + hm[1] + 90; // +1:30
        int endH = (minutes / 60) % 24;
        int endM = minutes % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", endH, endM);
    }
    private int[] parseHM(String s, int defH, int defM) {
        try {
            String[] p = s.split(":");
            int h = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]);
            return new int[]{h, m};
        } catch (Exception e) {
            return new int[]{defH, defM};
        }
    }
    private String selectedDateIso() {
        int d = selectedDate.get(Calendar.DAY_OF_MONTH);
        int m = selectedDate.get(Calendar.MONTH) + 1;
        int y = selectedDate.get(Calendar.YEAR);
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m, d);
    }

    private String uiDateToIso(String ui) {
        // ui: dd.MM.yyyy -> yyyy-MM-dd
        try {
            String[] p = ui.split("\\.");
            String dd = p[0];
            String mm = p[1];
            String yyyy = p[2];
            return yyyy + "-" + mm + "-" + dd;
        } catch (Exception e) {
            return selectedDateIso();
        }
    }

    private String isoToUi(String iso) {
        // iso: yyyy-MM-dd -> dd.MM.yyyy
        try {
            String[] p = iso.split("-");
            return p[2] + "." + p[1] + "." + p[0];
        } catch (Exception e) {
            return formatDate(selectedDate);
        }
    }

    private String normalizeTime(String t) {
        // "09:00:00" -> "09:00"
        if (t == null) return "";
        return t.length() >= 5 ? t.substring(0, 5) : t;
    }

    private void loadSlotsForSelectedDate() {
        String token = SessionManager.token(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Токен отсутствует", Toast.LENGTH_LONG).show();
            return;
        }

        ApiClient.getInstructorApi()
                .getScheduleByDate("Bearer " + token, selectedDateIso())
                .enqueue(new Callback<List<ScheduleSlotResponse>>() {
                    @Override
                    public void onResponse(Call<List<ScheduleSlotResponse>> call, Response<List<ScheduleSlotResponse>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(InstructorCalendarActivity.this,
                                    "Не удалось загрузить слоты: " + response.code(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        visibleSlots.clear();
                        for (ScheduleSlotResponse r : response.body()) {
                            visibleSlots.add(new Slot(
                                    r.id,
                                    isoToUi(r.date),
                                    normalizeTime(r.startTime),
                                    normalizeTime(r.endTime),
                                    r.studentFullName,
                                    r.status
                            ));
                        }

                        // сортировка по времени
                        Collections.sort(visibleSlots, Comparator.comparing(a -> a.start));

                        slotAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Call<List<ScheduleSlotResponse>> call, Throwable t) {
                        Toast.makeText(InstructorCalendarActivity.this,
                                "Ошибка сети: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }





}