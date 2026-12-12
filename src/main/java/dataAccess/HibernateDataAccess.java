package dataAccess;

import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Review;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.ReviewAlreadyExistException;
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

			db.createQuery("DELETE FROM Review").executeUpdate();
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
			
			Review r1 = new Review(s1, seller2, 5, "Oso ona!");
			s1.getReviews().add(r1);
			db.persist(r1);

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

	public Review createReview(Integer saleNumber, String sellerEmail, int rating, String comment)
			throws ParamNullException, ReviewAlreadyExistException {
		// TODO Auto-generated method stub
		if (saleNumber == null || sellerEmail == null)
			throw new ParamNullException("Parametroak ezin dira hutsak egon");
		if (rating < 1 || rating > 5)
			throw new IllegalArgumentException("Nota 1 eta 5 artekoa izan behar da");

		try {
			db.getTransaction().begin();

			Sale sale = db.find(Sale.class, saleNumber);
			Seller author = db.find(Seller.class, sellerEmail);

			if (sale == null || author == null) {
				db.getTransaction().rollback();
				return null;
			}
			TypedQuery<Long> query = db.createQuery("SELECT COUNT(r) FROM Review r where r.sale= :s AND r.author= :a",
					Long.class);
			query.setParameter("s", sale);
			query.setParameter("a", author);
			if (query.getSingleResult() > 0) {
				db.getTransaction().rollback();
				throw new ReviewAlreadyExistException("Dagoeneko baloratu duzu produktu hau");
			}

			Review review = new Review(sale, author, rating, comment);
			sale.getReviews().add(review);
			db.persist(review);
			db.getTransaction().commit();
			return review;
		} catch (RuntimeException e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();

			}
			throw e;
		}

	}
	public List<Review> getReviews(Integer saleNumber){
		TypedQuery<Review>query=db.createQuery(
				"SELECT r FROM Review r JOIN FETCH r.author WHERE r.sale.saleNumber= :n ORDER BY r.date DESC"
				,Review.class);
		query.setParameter("n", saleNumber);
		return query.getResultList();
	}
	public double  getAverageRating(Integer saleNumber) {
		TypedQuery<Double>query=db.createQuery(
				"SELECT AVG(r.rating) FROM Review r WHERE r.sale.saleNumber= :n"
				,Double.class);
		query.setParameter("n", saleNumber);
		Double avg=query.getSingleResult();
		return avg==null? 0 :avg;
	}
	
	public List<Sale> getSalesByDate(Date data) {
	    Date hasiera = UtilDate.trim(data);
	    Date bukaera = new Date(hasiera.getTime() + 24L * 60 * 60 * 1000);
	    TypedQuery<Sale> query = db.createQuery(
	        "SELECT s FROM Sale s WHERE s.pubDate >= :h AND s.pubDate < :b", Sale.class);
	    query.setParameter("h", hasiera);
	    query.setParameter("b", bukaera);
	    return query.getResultList();
	}
}
