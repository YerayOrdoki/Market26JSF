package dataAccess;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SellerAlreadyExistException;

public class HibernateDataAccess {

	public HibernateDataAccess() {
	}

	public void open() {
	}

	public void close() {
	};

	public void initializeDB() {
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return null;
	}

	public List<Sale> getSales(String desc) {
		return null;
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return null;
	}

	public Seller login(String email, String password) {
		return null;
	}

	public Seller register(String email, String name, String password)
			throws SellerAlreadyExistException, ParamNullException {
		return null;
	}

	public BufferedImage getFile(String fileName) {
		// TODO Auto-generated method stub
		return null;
	}
}
