package eredua.bean;

import java.io.Serializable;

import domain.Seller;
import exceptions.SellerAlreadyExistException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;


/**
 * AA ERABILERA (Perplexity): login eta erregistroaren logika klase honetan
 * bereiztea Perplexityrekin argitu nuen. EskaintzaBean-ek @Inject bidez
 * erabiltzen du saioa hasita dagoen egiaztatzeko eta erabiltzailearen emaila lortzeko.
 */
@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String pasahitza;
	private String izena;
	private Seller erabiltzailea;

	public String login() {
		try {
			Seller s = FacadeBean.getBusinessLogic().login(email, pasahitza);
			if (s == null) {
				mezua("Posta edo pasahitza okerra.");
				return null;
			}
			erabiltzailea = s;
			return "index?faces-redirect=true";
		} finally {
			pasahitza = null;
		}
	}

	public String erregistratu() {
		try {
			erabiltzailea = FacadeBean.getBusinessLogic().register(email, izena, pasahitza);
			return "index?faces-redirect=true";
		} catch (SellerAlreadyExistException e) {
			mezua(e.getMessage());
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			mezua("Ezin izan da erregistratu.");
			return null;
		} finally {
			pasahitza = null;
		}
	}

	public String logout() {
		erabiltzailea = null;
		email = null;
		pasahitza = null;
		izena = null;
		return "index?faces-redirect=true";
	}

	
	public boolean isSaioaHasita() {
		return erabiltzailea != null;
	}

	private void mezua(String testua) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, testua, null));
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPasahitza() {
		return pasahitza;
	}

	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public Seller getErabiltzailea() {
		return erabiltzailea;
	}
}