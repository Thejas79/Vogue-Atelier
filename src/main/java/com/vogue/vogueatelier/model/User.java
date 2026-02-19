package com.vogue.vogueatelier.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	@Column(unique = true, nullable = false)
	private String email;

	private String phone;

	private String customerType;

	private String address;

	private boolean newsletter;

	private boolean termsAccepted;

	private String password;



	public Long getId() { return id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }

	public String getCustomerType() { return customerType; }
	public void setCustomerType(String customerType) { this.customerType = customerType; }

	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }

	public boolean isNewsletter() { return newsletter; }
	public void setNewsletter(boolean newsletter) { this.newsletter = newsletter; }

	public boolean isTermsAccepted() { return termsAccepted; }
	public void setTermsAccepted(boolean termsAccepted) { this.termsAccepted = termsAccepted; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
