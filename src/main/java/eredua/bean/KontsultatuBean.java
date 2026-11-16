package eredua.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import domain.Sale;

@Named("kontsultatu")
@RequestScoped
public class KontsultatuBean {

	private String bilaketa = "";

	private List<Sale> eskaintzak = new ArrayList<>();

	public String getBilaketa() {
		return bilaketa;
	}

	public void setBilaketa(String bilaketa) {
		this.bilaketa = bilaketa;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}
	public void bilatu() {
	    eskaintzak = FacadeBean.getBusinessLogic().getSales(bilaketa);
	}

}