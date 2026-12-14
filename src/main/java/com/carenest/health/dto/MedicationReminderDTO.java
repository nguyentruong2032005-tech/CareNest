package com.carenest.health.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Lời nhắc thuốc và trạng thái ghi nhận liều trong ngày. */
public class MedicationReminderDTO {
    private int reminderId;
    private int recipientId;
    private String recipientName;
    private String medicationName;
    private String dosageInstruction;
    private LocalTime reminderTime;
    private LocalDate startDate;
    private LocalDate endDate;
    private String note;
    private String todayStatus;
    private boolean startsLater;

    public int getReminderId() { return reminderId; }
    public void setReminderId(int reminderId) { this.reminderId = reminderId; }
    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getMedicationName() { return medicationName; }
    public void setMedicationName(String medicationName) { this.medicationName = medicationName; }
    public String getDosageInstruction() { return dosageInstruction; }
    public void setDosageInstruction(String dosageInstruction) { this.dosageInstruction = dosageInstruction; }
    public LocalTime getReminderTime() { return reminderTime; }
    public void setReminderTime(LocalTime reminderTime) { this.reminderTime = reminderTime; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getTodayStatus() { return todayStatus; }
    public void setTodayStatus(String todayStatus) { this.todayStatus = todayStatus; }
    public boolean isStartsLater() { return startsLater; }
    public void setStartsLater(boolean startsLater) { this.startsLater = startsLater; }
}
