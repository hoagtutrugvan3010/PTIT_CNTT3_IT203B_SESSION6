import java.util.arraylist;
import java.util.list;

public class b3 {
    public static void main(String[] args) throws interruptedException {
        ticketpool rooma = new ticketpool("phòng a", 5);
        ticketpool roomb = new ticketpool("phòng b", 5);

        bookingcounter quay1 = new bookingcounter("quầy 1", rooma, roomb);
        bookingcounter quay2 = new bookingcounter("quầy 2", rooma, roomb);
        ticketsupplier supplier = new ticketsupplier(rooma, roomb, 3, 3000, 2);

        thread t1 = new thread(quay1);
        thread t2 = new thread(quay2);
        thread ts = new thread(supplier);

        t1.start();
        t2.start();
        ts.start();

        t1.join();
        t2.join();
        ts.join();

        System.out.println("--- kết quả cuối cùng ---");
        System.out.println(quay1.getname() + " bán được: " + quay1.gettotal() + " vé");
        System.out.println(quay2.getname() + " bán được: " + quay2.gettotal() + " vé");
        System.out.println("vé còn lại " + rooma.getname() + ": " + rooma.getcount());
        System.out.println("vé còn lại " + roomb.getname() + ": " + roomb.getcount());
    }
}

class ticket {
    private String id;
    public ticket(String id) { this.id = id; }
    public String getid() { return id; }
}

class ticketpool {
    private String name;
    private list<ticket> tickets = new arraylist<>();
    private int nextid = 1;

    public ticketpool(String name, int initialcount) {
        this.name = name;
        addtickets(initialcount);
    }

    public synchronized void addtickets(int count) {
        for (int i = 0; i < count; i++) {
            String prefix = name.contains("a") ? "a-" : "b-";
            tickets.add(new ticket(prefix + String.format("%03d", nextid++)));
        }
    }

    public synchronized ticket sell() {
        if (tickets.isempty()) return null;
        return tickets.remove(0);
    }

    public String getname() { return name; }
    public synchronized int getcount() { return tickets.size(); }
}

class ticketsupplier implements runnable {
    private ticketpool rooma;
    private ticketpool roomb;
    private int supplycount;
    private int interval;
    private int rounds;

    public ticketsupplier(ticketpool a, ticketpool b, int sc, int iv, int rd) {
        this.rooma = a;
        this.roomb = b;
        this.supplycount = sc;
        this.interval = iv;
        this.rounds = rd;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < rounds; i++) {
                thread.sleep(interval);
                rooma.addtickets(supplycount);
                roomb.addtickets(supplycount);
                System.out.println("nhà cung cấp: đã thêm " + supplycount + " vé vào " + rooma.getname());
                System.out.println("nhà cung cấp: đã thêm " + supplycount + " vé vào " + roomb.getname());
            }
        } catch (interruptedException e) {}
    }
}

class bookingcounter implements runnable {
    private String name;
    private ticketpool ra;
    private ticketpool rb;
    private int total = 0;

    public bookingcounter(String name, ticketpool ra, ticketpool rb) {
        this.name = name;
        this.ra = ra;
        this.rb = rb;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            ticket ta = ra.sell();
            if (ta != null) {
                total++;
                System.out.println(name + " đã bán vé " + ta.getid());
            }
            ticket tb = rb.sell();
            if (tb != null) {
                total++;
                System.out.println(name + " đã bán vé " + tb.getid());
            }
            try { thread.sleep(500); } catch (interruptedException e) {}
        }
    }

    public String getname() { return name; }
    public int gettotal() { return total; }
}