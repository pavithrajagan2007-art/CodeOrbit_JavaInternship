
public class Student {

    private String rollNumber;
    private String name;
    private double subject1;
    private double subject2;
    private double subject3;

    public Student(String rollNumber, String name,
                   double subject1, double subject2,
                   double subject3) {

        this.rollNumber = rollNumber;
        this.name = name;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getName() {
        return name;
    }

    public double getTotal() {
        return subject1 + subject2 + subject3;
    }

    public double getAverage() {
        return getTotal() / 3;
    }

    public String getGrade() {

        double average = getAverage();

        if (average >= 90)
            return "A";
        else if (average >= 80)
            return "B";
        else if (average >= 70)
            return "C";
        else if (average >= 60)
            return "D";
        else
            return "F";
    }

    public double getSubject1() {
        return subject1;
    }

    public double getSubject2() {
        return subject2;
    }

    public double getSubject3() {
        return subject3;
    }

    public void updateDetails(String name, double s1,
                              double s2, double s3) {

        this.name = name;
        this.subject1 = s1;
        this.subject2 = s2;
        this.subject3 = s3;
    }
}