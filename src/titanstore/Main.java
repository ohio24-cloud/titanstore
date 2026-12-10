package titanstore;

public class Main {
    public static void main(String args[]) {
        MemTable m = new MemTable();
        m.put("name", "Anand");
        m.put("city", "Kanpur");
        System.out.println(m.get("name"));
        m.delete("city");
        System.out.println(m.get("city"));
        System.out.println(m.size());

    }

}