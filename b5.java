public class b2 {
    public static void main(String[] args) throws interruptedException {
        ticketpool rooma = new ticketpool("phòng a", 2);

        thread quay1 = new thread(new bookingcounter("quầy 1", rooma));
        thread quay2 = new thread(new bookingcounter("quầy 2", rooma));

        quay1.start();
        quay2.start();

        thread.sleep(2000);

        thread nhacungcap = new thread(() -> {
            rooma.addtickets(3);
        });

        nhacungcap.start();
    }
}

class ticketpool {
    private String name;
    private int tickets;

    public ticketpool(String name, int tickets) {
        this.name = name;
        this.tickets = tickets;
    }

    public synchronized void sellticket(String countername) {
        while (tickets <= 0) {
            try {
                System.out.println(countername + ": hết vé " + name + ", đang chờ...");
                wait();
            } catch (interruptedException e) {
                return;
            }
        }
        tickets--;
        System.out.println(countername + " bán vé " + name + " thành công. còn lại: " + tickets);
    }

    public synchronized void addtickets(int amount) {
        System.out.println("nhà cung cấp: đã thêm " + amount + " vé vào " + name);
        this.tickets += amount;
        notifyall();
    }
}

class bookingcounter implements runnable {
    private String name;
    private ticketpool pool;

    public bookingcounter(String name, ticketpool pool) {
        this.name = name;
        this.pool = pool;
    }

    @Override
    public void run() {
        for (int i = 0; i < 3; i++) {
            pool.sellticket(name);
            try {
                thread.sleep(100);
            } catch (interruptedException e) {}
        }
    }
}