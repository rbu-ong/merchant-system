public class Customer {
    private int id;
    private String first_name;
    private String last_name;
    private String email;
    private String contact_number;
    private String status;

    public Customer(int id, String fn, String ln, String addr, String contact, String status){
        this.id = id; this.first_name = fn; this.last_name = ln; this.email = addr; this.contact_number = contact; this.status = status;
    }

    public int getId(){ return id; }
    public String getFirstName(){ return first_name; }
    public String getLastName(){ return last_name; }
    public String getAddress(){ return email; }
    public String getContact(){ return contact_number; }
    public String getStatus(){ return status; }

    public void setId(int i){ this.id = i; }
    public void setFirstName(String f){ this.first_name = f; }
    public void setLastName(String l){ this.last_name = l; }
    public void setAddress(String a){ this.email = a; }
    public void setContact(String c){ this.contact_number = c; }
    public void setStatus(String s){ this.status = s; }
}
    