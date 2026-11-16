package eredua.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

@Named("hasiera")
@RequestScoped
public class HasieraBean {
	private String izena;
	private String mezua = "MarketJSF martxan dago";

	public String getIzena() {
		return izena;
	}

	public String getMezua() {
		return mezua;
	}

	public void setMezua(String mezua) {
		this.mezua = mezua;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public void agurtu() {
		if (izena == null || izena.isBlank()) {
			mezua = "Idatzi zure izena.";
		} else {
			mezua = "Kaixo, " + izena.trim() + "! JSF eta beana ondo dabiltza.";
		}
	}

}
