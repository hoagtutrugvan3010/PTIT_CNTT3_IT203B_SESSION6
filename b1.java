import java.util.concurrent.atomic.atomicinteger;

public class b1 {
    public static void main(String[] args) throws interruptedException {
        ticketpool rooma = new ticketpool("phòng a", 2);
        ticketpool roomb = new ticketpool("phòng b", 2);

        System.out.println("--- bắt đầu chạy (phòng chống deadlock bằng sắp xếp thứ tự khóa) ---");

        thread quay1 = new thread(new bookingcounter("quầy 1", rooma, roomb));
        thread quay2 = new thread(new bookingcounter("quầy 2", roomb, rooma));

        quay1.start();
        quay2.start();

        quay1.join();
        quay2.join();

        System.out.println("--- chương trình kết thúc ổn định ---");
    }
}

class ticketpool {
    private String name;
    private int count;

    public ticketpool(String name, int count) {
        this.name = name;
        this.count = count;
    }

    public String getname() {
        return name;
    }

    public boolean hasway() {
        return count > 0;
    }

    public void sell() {
        count--;
    }

    public int getcount() {
        return count;
    }
}

class bookingcounter implements runnable {
    private String countername;
    private ticketpool p1;
    private ticketpool p2;

    public bookingcounter(String name, ticketpool p1, ticketpool p2) {
        this.countername = name;
        this.p1 = p1;
        this.p2 = p2;
    }

    @Override
    public void run() {
        for (int i = 0; i < 3; i++) {
            sellcombo();
            try {
                thread.sleep(200);
            } catch (interruptedException e) {}
        }
    }

    private void sellcombo() {
        ticketpool first = p1.getname().compareto(p2.getname()) < 0 ? p1 : p2;
        ticketpool second = first == p1 ? p2 : p1;

        synchronized (first) {
            try {
                thread.sleep(50);
            } catch (interruptedException e) {}

            synchronized (second) {
                if (first.hasway() && second.hasway()) {
                    first.sell();
                    second.sell();
                    System.out.println(countername + " bán combo thành công: " + first.getname() + " & " + second.getname());
                } else {
                    System.out.println(countername + ": hết vé phòng, bán combo thất bại");
                }
            }
        }
    }
}