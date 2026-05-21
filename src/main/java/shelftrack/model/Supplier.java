package shelftrack.model;

import java.util.Objects;

public class Supplier {

    private Integer id;
    private String firstName;
    private String lastName;
    private String companyName;
    private String phone;
    private String email;
    private String note;

    public Supplier() {
    }

    public Supplier(
            Integer id,
            String firstName,
            String lastName,
            String companyName,
            String phone,
            String email,
            String note
    ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.companyName = companyName;
        this.phone = phone;
        this.email = email;
        this.note = note;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Supplier supplier)) {
            return false;
        }
        return Objects.equals(id, supplier.id)
                && Objects.equals(firstName, supplier.firstName)
                && Objects.equals(lastName, supplier.lastName)
                && Objects.equals(companyName, supplier.companyName)
                && Objects.equals(phone, supplier.phone)
                && Objects.equals(email, supplier.email)
                && Objects.equals(note, supplier.note);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, companyName, phone, email, note);
    }
}
