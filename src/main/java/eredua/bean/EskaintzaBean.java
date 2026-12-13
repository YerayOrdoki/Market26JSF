package eredua.bean;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Base64;

import configuration.UtilDate;
import domain.Sale;
import java.io.Serializable;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import jakarta.inject.Inject;
import domain.Review;
import exceptions.ReviewAlreadyExistException;

@Named("eskaintzaBean")
@SessionScoped
public class EskaintzaBean implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// AA ERABILERA (Perplexity): login eta erregistroaren logika LoginBean-era
	// bereizi nuen. Perplexityri galdetu nion bi beanak batera erabil zitzaketen
	// eta @Inject (jakarta.inject) erabiliz bean batetik bestearen metodoak
	// deitu daitezkeela argitu zidan.
	
	@Inject
	private LoginBean loginBean;
	private Sale aukeratutakoEskaintza;

	// Hasierako datuak
	private String izena;
	private String mezua = "MarketJSF martxan dago";

	// Eskaintza sortzeko datuak
	private String izenburua;
	private String deskribapena;
	private int egoera;
	private Float prezioa;
	private Date argitaratzeData = new Date();
	private String saltzaileEmaila;
	private transient Part irudia;

	// Eskaintzak kontsultatzeko datuak
	private String bilaketa = "";
	private List<Sale> eskaintzak = new ArrayList<>();

	private int nota = 5;
	private String iruzkina;
	private List<Review> berrikuspenak = new ArrayList<>();
	private double batezBestekoa;
	private Date bilaketaData;

	public void agurtu() {
		if (izena == null || izena.isBlank()) {
			mezua = "Idatzi zure izena.";
		} else {
			mezua = "Kaixo, " + izena.trim() + "! JSF eta beana ondo dabiltza.";
		}
	}

	public void bilatuDataz() {
		if (bilaketaData == null) {
			erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Data bat aukeratu behar da.");
			eskaintzak = new ArrayList<>();
			return;
		}
		eskaintzak = FacadeBean.getBusinessLogic().getSalesByDate(bilaketaData);
		if (eskaintzak.isEmpty())
			erakutsiMezua(FacesMessage.SEVERITY_INFO, "Ez dago eskaintzarik data horretan.");
	}

	public String hasiDataBilaketa() {
		bilaketaData = null;
		eskaintzak = new ArrayList<>();
		return "bilatuDataz?faces-redirect=true";
	}

	public void sortuEskaintza() {
		File fitxategia = null;

		try {
			fitxategia = prestatuIrudia();
			// AA: LoginBean-eko saioa eta emaila hemen erabiltzen dira (@Inject-ri esker).
			if (!loginBean.isSaioaHasita()) {
				erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Saioa hasi behar duzu eskaintza sortzeko.");
				return;
			}
			Sale eskaintza = FacadeBean.getBusinessLogic().createSale(izenburua, deskribapena, egoera, prezioa,
					UtilDate.trim(argitaratzeData), loginBean.getErabiltzailea().getEmail(), fitxategia);

			if (eskaintza == null) {
				erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Ez da eskaintza sortu.");
			} else {
				erakutsiMezua(FacesMessage.SEVERITY_INFO, "Eskaintza ondo sortu da.");
				garbituFormularioa();
			}

		} catch (Exception e) {
			e.printStackTrace();

			erakutsiMezua(FacesMessage.SEVERITY_ERROR, e.getMessage());

		} finally {
			irudia = null;
			if (fitxategia != null) {
				try {
					Files.deleteIfExists(fitxategia.toPath());
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	private void garbituFormularioa() {
		izenburua = null;
		deskribapena = null;
		egoera = 0;
		prezioa = null;
		argitaratzeData = null;
		saltzaileEmaila = null;
		irudia = null;
	}

	public void bilatu() {
		eskaintzak = FacadeBean.getBusinessLogic().getSales(bilaketa);
	}

	private void erakutsiMezua(FacesMessage.Severity maila, String testua) {

		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(maila, testua, null));
	}

	public String ikusiEskaintza(Sale eskaintza) {
		aukeratutakoEskaintza = eskaintza;
		nota = 5;
		iruzkina = null;
		kargatuBalorazioak();
		return "produktua?faces-redirect=true";
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getMezua() {
		return mezua;
	}

	public void setMezua(String mezua) {
		this.mezua = mezua;
	}

	public String getIzenburua() {
		return izenburua;
	}

	public void setIzenburua(String izenburua) {
		this.izenburua = izenburua;
	}

	public String getDeskribapena() {
		return deskribapena;
	}

	public void setDeskribapena(String deskribapena) {
		this.deskribapena = deskribapena;
	}

	public int getEgoera() {
		return egoera;
	}

	public void setEgoera(int egoera) {
		this.egoera = egoera;
	}

	public Float getPrezioa() {
		return prezioa;
	}

	public void setPrezioa(Float prezioa) {
		this.prezioa = prezioa;
	}

	public Date getArgitaratzeData() {
		return argitaratzeData;
	}

	public void setArgitaratzeData(Date argitaratzeData) {
		this.argitaratzeData = argitaratzeData;
	}

	public String getSaltzaileEmaila() {
		return saltzaileEmaila;
	}

	public void setSaltzaileEmaila(String saltzaileEmaila) {
		this.saltzaileEmaila = saltzaileEmaila;
	}

	public Part getIrudia() {
		return irudia;
	}

	public void setIrudia(Part irudia) {
		this.irudia = irudia;
	}

	public String getBilaketa() {
		return bilaketa;
	}

	public void setBilaketa(String bilaketa) {
		this.bilaketa = bilaketa;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	// AA ERABILERA (Perplexity): irudiak tratatzeko metodo hau AAri galdetuta
	// sortu zen. Igotako irudia aldi baterako fitxategi batera kopiatzen da
	// eta src/main/resources/images karpetan gordetzeko prestatzen da.
	
	private File prestatuIrudia() throws IOException {
		if (irudia == null || irudia.getSize() == 0) {
			return null;
		}

		Files.createDirectories(Paths.get("src", "main", "resources", "images"));

		Path behinBehinekoa = Files.createTempFile("market-irudia-", ".png");

		try (InputStream input = irudia.getInputStream()) {
			Files.copy(input, behinBehinekoa, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			Files.deleteIfExists(behinBehinekoa);
			throw e;
		}

		return behinBehinekoa.toFile();
	}
	// AA ERABILERA (Perplexity): metodo honek irudia karpetatik irakurri eta
	// Base64 bihurtzen du, orrian erakusteko (data:image/png;base64,...).
	public String getProduktuarenIrudia() {
		if (aukeratutakoEskaintza == null || aukeratutakoEskaintza.getFile() == null
				|| aukeratutakoEskaintza.getFile().isBlank()) {
			return null;
		}

		Path karpeta = Paths.get("src", "main", "resources", "images").toAbsolutePath().normalize();

		Path fitxategia = karpeta.resolve(aukeratutakoEskaintza.getFile()).normalize();

		if (!fitxategia.startsWith(karpeta) || !Files.isRegularFile(fitxategia)) {
			return null;
		}

		try {
			byte[] edukia = Files.readAllBytes(fitxategia);

			return "data:image/png;base64," + Base64.getEncoder().encodeToString(edukia);

		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	private void kargatuBalorazioak() {
		if (aukeratutakoEskaintza == null) {
			berrikuspenak = new ArrayList<>();
			batezBestekoa = 0;
			return;
		}
		Integer zenbakia = aukeratutakoEskaintza.getSaleNumber();
		berrikuspenak = FacadeBean.getBusinessLogic().getReviews(zenbakia);
		batezBestekoa = FacadeBean.getBusinessLogic().getAverageRating(zenbakia);
	}

	public void bidaliBalorazioa() {
		if (aukeratutakoEskaintza == null) {
			erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Ez duzu produkturik aukeratu.");
			return;
		}
		if (!loginBean.isSaioaHasita()) {
			erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Saioa hasi behar duzu baloratzeko.");
			return;
		}
		try {
			Review r = FacadeBean.getBusinessLogic().createReview(aukeratutakoEskaintza.getSaleNumber(),
					loginBean.getErabiltzailea().getEmail(), nota, iruzkina);
			if (r == null) {
				erakutsiMezua(FacesMessage.SEVERITY_ERROR, "Ez da balorazioa sortu.");
			} else {
				erakutsiMezua(FacesMessage.SEVERITY_INFO, "Eskerrik asko zure iritziagatik!");
				nota = 5;
				iruzkina = null;
				kargatuBalorazioak();
			}
		} catch (ReviewAlreadyExistException e) {
			erakutsiMezua(FacesMessage.SEVERITY_WARN, e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			erakutsiMezua(FacesMessage.SEVERITY_ERROR, e.getMessage());
		}
	}

	public int getNota() {
		return nota;
	}

	public void setNota(int nota) {
		this.nota = nota;
	}

	public String getIruzkina() {
		return iruzkina;
	}

	public void setIruzkina(String iruzkina) {
		this.iruzkina = iruzkina;
	}

	public List<Review> getBerrikuspenak() {
		return berrikuspenak;
	}

	public double getBatezBestekoa() {
		return batezBestekoa;
	}

	public LoginBean getLoginBean() {
		return loginBean;
	}

	public void setLoginBean(LoginBean loginBean) {
		this.loginBean = loginBean;
	}

	public Date getBilaketaData() {
		return bilaketaData;
	}

	public void setBilaketaData(Date bilaketaData) {
		this.bilaketaData = bilaketaData;
	}

	public void setBerrikuspenak(List<Review> berrikuspenak) {
		this.berrikuspenak = berrikuspenak;
	}

	public void setBatezBestekoa(double batezBestekoa) {
		this.batezBestekoa = batezBestekoa;
	}

}