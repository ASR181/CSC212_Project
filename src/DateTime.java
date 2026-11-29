// Represents a date and time (year, month, day, hour, minute)
public class DateTime implements IDateTime {

    private int year;
    private int month;
    private int day;
    private int hour;
    private int minute;

    public DateTime(int year, int month, int day, int hour, int minute) {
        // ranges are taken from the comments in IDateTime
        if (month < 1 || month > 12)
            throw new IllegalArgumentException("Invalid month: " + month);
        if (day < 1 || day > 31)
            throw new IllegalArgumentException("Invalid day: " + day);
        if (hour < 0 || hour > 23)
            throw new IllegalArgumentException("Invalid hour: " + hour);
        if (minute < 0 || minute > 59)
            throw new IllegalArgumentException("Invalid minute: " + minute);

        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
    }

    @Override
    public int getYear() {
        return year;
    }

    @Override
    public int getMonth() {
        return month;
    }

    @Override
    public int getDay() {
        return day;
    }

    @Override
    public int getHour() {
        return hour;
    }

    @Override
    public int getMinute() {
        return minute;
    }

    // e.g. "10/28/2026 08:45"
    @Override
    public String format() {
        return twoDigits(month) + "/" + twoDigits(day) + "/" + year + " " + twoDigits(hour) + ":" + twoDigits(minute);
    }

    // adds a 0 before numbers less than 10 (5 -> "05")
    private String twoDigits(int n) {
        if (n < 10)
            return "0" + n;
        return "" + n;
    }

    // compare year first, then month, day, hour, and minute
    @Override
    public int compareTo(IDateTime other) {
        if (year != other.getYear())
            return year - other.getYear();
        if (month != other.getMonth())
            return month - other.getMonth();
        if (day != other.getDay())
            return day - other.getDay();
        if (hour != other.getHour())
            return hour - other.getHour();
        return minute - other.getMinute();
    }

    @Override
    public String toString() {
        return format();
    }
}
