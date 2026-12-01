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

import configuration.UtilDate;

public class HibernateDataAccess {

	private EntityManager db;
	private static boolean hasieratu = false;

	public static void main(String[] args) {
		if (hasieratu) {
			HibernateDataAccess da = new HibernateDataAccess();
			da.open();
			da.initializeDB();
			System.out.println(da.getSales(""));
			da.close();
			System.exit(0);
		}
	}

	public HibernateDataAccess() {
	}

	public void open() {
		db = JPAUtil.getEntityManager();
	}

	public void close() {
		if (db != null && db.isOpen()) {
			db.close();
		}
	};

	public void initializeDB() {
		try {
			db.getTransaction().begin();

			db.createQuery("DELETE FROM Sale").executeUpdate();
			db.createQuery("DELETE FROM Seller").executeUpdate();

			Seller seller1 = new Seller("seller1@gmail.com", "Seller One", "123");
			Seller seller2 = new Seller("seller2@gmail.com", "Seller Two", "123");
			db.persist(seller1);
			db.persist(seller2);

			Date today = UtilDate.trim(new Date());
			Sale s1 = seller1.addSale("Bizikleta", "Mendiko bizikleta", 1, 150f, today, null);
			Sale s2 = seller2.addSale("Telefonoa", "Telefono mugikorra", 2, 80f, today, null);
			db.persist(s1);
			db.persist(s2);

			db.getTransaction().commit();
		} catch (RuntimeException e) {
			if (db.getTransaction().isActive())
				db.getTransaction().rollback();
			throw e;
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException("Parametroak ezin dira hutsak egon");

		if (pubDate.before(UtilDate.trim(new Date())))
			throw new MustBeLaterThanTodayException("Argitaratze-data gaurkoa edo geroagokoa izan behar da");

		try {
			db.getTransaction().begin();

			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller == null) {
				db.getTransaction().rollback();
				return null;
			}
			if (seller.doesSaleExists(title)) {
				db.getTransaction().rollback();
				throw new SaleAlreadyExistException("Izenbu orrekin eskaintza bat badago jada.");
			}
			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			db.persist(sale);
			db.getTransaction().commit();
			return sale;
		} catch (Exception e) {
			if (db.getTransaction().isActive())
				db.getTransaction().rollback();
			throw e;

		}

	}

	public List<Sale> getSales(String desc) {
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :d", Sale.class);
		query.setParameter("d", "%" + desc + "%");
		return query.getResultList();
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :d AND s.pubDate <= :p",
				Sale.class);
		query.setParameter("d", "%" + desc + "%");
		query.setParameter("p", pubDate);
		return query.getResultList();
	}

	public Seller login(String email, String password) {
		if (email == null || password == null) {
			return null;
		}
		Seller seller = db.find(Seller.class, email);
		if (seller != null && password.equals(seller.getPassword()))
			return seller;
		return null;
	}

	public Seller register(String email, String name, String password)
			throws SellerAlreadyExistException, ParamNullException {
		if (email == null || name == null || password == null)
			throw new ParamNullException("Parametroak ezin dira hutsak egon");
		if (db.find(Seller.class, email) != null)
			throw new SellerAlreadyExistException("Posta elektroniko hori lehendik erregistratuta dago.");

		try {
			db.getTransaction().begin();
			Seller seller = new Seller(email, name, password);
			db.persist(seller);
			db.getTransaction().commit();
			return seller;

		} catch (RuntimeException e) {
			if (db.getTransaction().isActive())
				db.getTransaction().rollback();
			throw e;
		}
	}

	public BufferedImage getFile(String fileName) {
		// TODO Auto-generated method stub
		return null;
	}
}
