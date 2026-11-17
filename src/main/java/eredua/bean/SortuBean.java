package eredua.bean;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;

import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;

@Named("sortu")
@RequestScoped
public class SortuBean {

    private String izenburua;
    private String deskribapena;
    private int egoera;
    private Float prezioa;
    private Date argitaratzeData = new Date();
    private String saltzaileEmaila;
    private Part irudia;

    public void sortuEskaintza() {

        File fitxategia = null;

        try {
            fitxategia = prestatuIrudia();

            Sale eskaintza = FacadeBean.getBusinessLogic().createSale(
                    izenburua,
                    deskribapena,
                    egoera,
                    prezioa,
                    UtilDate.trim(argitaratzeData),
                    saltzaileEmaila,
                    fitxategia
            );

            if (eskaintza == null) {
                mezua(
                        FacesMessage.SEVERITY_ERROR,
                        "Ez da eskaintza sortu."
                );
            } else {
                mezua(
                        FacesMessage.SEVERITY_INFO,
                        "Eskaintza ondo sortu da."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();

            mezua(
                    FacesMessage.SEVERITY_ERROR,
                    e.getMessage()
            );

        } finally {
            if (fitxategia != null) {
                try {
                    Files.deleteIfExists(fitxategia.toPath());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private File prestatuIrudia() throws IOException {

        if (irudia == null || irudia.getSize() == 0) {
            return null;
        }

        Files.createDirectories(
                Paths.get("src", "main", "resources", "images")
        );

        Path behinBehinekoa = Files.createTempFile(
                "market-irudia-", ".png"
        );

        try (InputStream input = irudia.getInputStream()) {
            Files.copy(
                    input,
                    behinBehinekoa,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            Files.deleteIfExists(behinBehinekoa);
            throw e;
        }

        return behinBehinekoa.toFile();
    }

    private void mezua(
            FacesMessage.Severity maila,
            String testua) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(maila, testua, null)
        );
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
}