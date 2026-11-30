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
import jakarta.persistence.*;
import eredua.JPAUtil;
import java.util.ResourceBundle;

public class HibernateDataAccess {
	
	private EntityManager db;
	
	public HibernateDataAccess() {
	}

	public void open() {
		db=JPAUtil.getEntityManager();
	}

	public void close() {
		if (db!=null&& db.isOpen()) {
			db.close();
		}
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
		if(email==null||password==null) {
			return null;
		}
		Seller seller =db.find(Seller.class, email);
		if(seller!=null&&password.equals(seller.getPassword())) 
			return seller;
		return null;
	}

	public Seller register(String email, String name, String password)
			throws SellerAlreadyExistException, ParamNullException {
		if(email==null|| name==null||password==null)
			throw new ParamNullException("Parametroak ezin dira hutsak egon");
		if(db.find(Seller.class, email)!=null)
			throw new SellerAlreadyExistException("Posta elektroniko hori lehendik erregistratuta dago.");
		
		try {
			db.getTransaction().begin();
			Seller seller=new Seller(email,name,password);
			db.persist(seller);
			db.getTransaction().commit();
			return seller;
			
		} catch(RuntimeException e) {
			if(db.getTransaction().isActive()) 
				db.getTransaction().rollback();
			throw e;
		}
	}

	public BufferedImage getFile(String fileName) {
		// TODO Auto-generated method stub
		return null;
	}
}
