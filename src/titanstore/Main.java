package titanstore;

public class Main {
    public static void main(String[] args) {
        try (TitanStore db = new TitanStore()) {
            // Restart check: Pehli run mein null aayega, doosri run mein "Anand" recover
            // hoga!
            System.out.println("Before write -> name = " + db.get("name"));

            db.put("name", "Anand");
            db.put("branch", "CSE_2027");
            System.out.println("After write  -> name = " + db.get("name"));

            db.delete("branch");
            System.out.println("After delete -> branch = " + db.get("branch"));

            try {
                db.put("", "x");
            } catch (IllegalArgumentException e) {
                System.out.println("Validation OK -> " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}