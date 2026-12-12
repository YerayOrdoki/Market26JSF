package businessLogic;

import java.io.File;
import java.util.Date;
import java.util.List;

import dataAccess.HibernateDataAccess;
import domain.Review;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.ReviewAlreadyExistException;
import exceptions.SaleAlreadyExistException;
import exceptions.SellerAlreadyExistException;

/**
 * It implements the business logic as a web service.
 */

public class BLFacadeImplementation implements BLFacade {
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager = da;
	}

	/**
	 * {@inheritDoc}
	 */

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		dbManager.open();
		Sale product = dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
		dbManager.close();
		return product;
	};

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc) {
		dbManager.open();
		List<Sale> rides = dbManager.getSales(desc);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		dbManager.open();
		List<Sale> rides = dbManager.getPublishedSales(desc, pubDate);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */

	public void initializeBD() {
		dbManager.open();
		dbManager.initializeDB();
		dbManager.close();
	}

	public Seller login(String email, String password) {
		dbManager.open();
		Seller seller = dbManager.login(email, password);
		dbManager.close();
		return seller;
	}

	public Seller register(String email, String name, String password)
			throws SellerAlreadyExistException, ParamNullException {
		dbManager.open();
		try {
			return dbManager.register(email, name, password);
		} finally {
			dbManager.close();
		}
	}

	public Review createReview(Integer saleNumber, String sellerEmail, int rating, String comment)
			throws ParamNullException, ReviewAlreadyExistException {
		dbManager.open();
		try {
			return dbManager.createReview(saleNumber, sellerEmail, rating, comment);
		} finally {
			dbManager.close();
		}

	}

	public List<Review> getReviews(Integer saleNumber) {
		dbManager.open();
		try {
			return dbManager.getReviews(saleNumber);
		} finally {
			dbManager.close();
		}
	}

	public double getAverageRating(Integer saleNumber) {
		dbManager.open();
		try {
			return dbManager.getAverageRating(saleNumber);
		} finally {
			dbManager.close();
		}
	}
	
	public List<Sale> getSalesByDate(Date data) {
	    dbManager.open();
	    try {
	        return dbManager.getSalesByDate(data);
	    } finally {
	        dbManager.close();
	    }
	}	

}
