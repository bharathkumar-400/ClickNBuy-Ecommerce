package com.m15.clicknbuy.service.impl;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;

import com.m15.clicknbuy.dao.UserDao;
import com.m15.clicknbuy.dto.PasswordDto;
import com.m15.clicknbuy.dto.UserDto;
import com.m15.clicknbuy.entity.CartItem;
import com.m15.clicknbuy.entity.Order;
import com.m15.clicknbuy.entity.OrderItem;
import com.m15.clicknbuy.entity.Product;
import com.m15.clicknbuy.entity.User;
import com.m15.clicknbuy.repository.CartItemRepository;
import com.m15.clicknbuy.repository.OrderItemRepository;
import com.m15.clicknbuy.repository.OrderRepository;
import com.m15.clicknbuy.repository.ProductRepository;
import com.m15.clicknbuy.service.UserService;
import com.m15.clicknbuy.util.OtpSender;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	UserDao userDao;

	@Autowired
	ProductRepository productRepository;

	@Autowired
	PasswordEncoder encoder;

	@Autowired
	CartItemRepository itemRepository;

	@Value("${razorpay.id}")
	private String razorpayKeyId;

	@Value("${razorpay.secret}")
	private String razorpayKeySecret;

	@Autowired
	OtpSender otpSender;

	@Autowired
	OrderItemRepository orderItemRepository;

	@Autowired
	OrderRepository orderRepository;

	@Override
	public String registerUser(UserDto userDto, BindingResult result, HttpSession session) {

		if (!userDto.getPassword().equals(userDto.getConfirmPassword()))
			result.rejectValue("confirmPassword", "error.confirmPassword",
					"* Password and Confirm Password Shoulb be Same");

		if (userDao.emailExists(userDto.getEmail()))
			result.rejectValue("email", "error.email", "* Email Should be Unique");

		if (userDao.mobileExists(userDto.getMobile()))
			result.rejectValue("mobile", "error.mobile", "* Mobile Number Should be Unique");

		if (result.hasErrors())
			return "register.html";
		else {

			User user = new User(
					null,
					userDto.getName(),
					userDto.getEmail(),
					encoder.encode(userDto.getPassword()),
					userDto.getMobile(),
					userDto.getGender(),
					0,
					true,
					"ROLE_USER",
					null
			);

			userDao.save(user);

			session.setAttribute("success", "Registration Successful");

			return "redirect:/login";
		}
	}

	@Override
	public String confirmOtp(Long id, int otp, HttpSession session) {
		User user = userDao.findById(id);
		if (user.getOtp() == otp) {
			if (user.getCreatedTime().plusMinutes(5).isAfter(LocalDateTime.now())) {
				user.setVerified(true);
				user.setOtp(0);
				userDao.save(user);
				session.setAttribute("success", "Account Created Success");
				return "redirect:/login";
			} else {
				session.setAttribute("id", user.getId());
				session.setAttribute("error", "Otp Expired, try resending");
				return "redirect:/otp";
			}
		} else {
			session.setAttribute("id", user.getId());
			session.setAttribute("error", "Invalid OTP , Try Again");
			return "redirect:/otp";
		}
	}

	@Override
	public String resendOtp(Long id, HttpSession session) {
		User user = userDao.findById(id);
		int otp = new Random().nextInt(100000, 1000000);
		user.setOtp(otp);
		otpSender.sendOtpThruEmail(user.getEmail(), otp, user.getName());
		otpSender.sendOtpThruMobile(user.getMobile(), otp, user.getName());
		user.setCreatedTime(LocalDateTime.now());
		userDao.save(user);
		session.setAttribute("success", "Otp Re-sent Success");
		session.setAttribute("id", user.getId());
		return "redirect:/otp";
	}

	@Override
	public String forgotPassword(String email, HttpSession session) {
		Optional<User> opUser = userDao.findByEmail(email);
		if (opUser.isEmpty()) {
			session.setAttribute("error", "No Account with entered Email");
			return "redirect:/forgot-password";
		} else {
			User user = opUser.get();
			int otp = new Random().nextInt(100000, 1000000);
			user.setOtp(otp);
			otpSender.sendOtpThruEmail(user.getEmail(), otp, user.getName());
			user.setCreatedTime(LocalDateTime.now());
			userDao.save(user);
			session.setAttribute("success", "Otp Sent Success");
			session.setAttribute("id", user.getId());
			return "redirect:/reset-password";
		}
	}

	@Override
	public String resetPassword(@Valid PasswordDto passwordDto, BindingResult result, HttpSession session, Long id,
			ModelMap map) {
		if (!passwordDto.getPassword().equals(passwordDto.getConfirmPassword()))
			result.rejectValue("password", "error.password", "* Password and Confirm Password Should be matching");

		if (result.hasErrors()) {
			map.put("id", id);
			return "/reset-password";
		} else {
			User user = userDao.findById(id);
			if (user.getOtp() == passwordDto.getOtp()) {
				if (user.getCreatedTime().plusMinutes(5).isAfter(LocalDateTime.now())) {
					user.setPassword(encoder.encode(passwordDto.getPassword()));
					user.setOtp(0);
					user.setVerified(true);
					userDao.save(user);
					session.setAttribute("success", "Password Reset Success");
					return "redirect:/login";
				} else {
					session.setAttribute("id", user.getId());
					session.setAttribute("error", "Otp expired retry");
					session.setAttribute("id", user.getId());
					return "redirect:/reset-password";
				}
			} else {
				session.setAttribute("id", user.getId());
				session.setAttribute("error", "Invalid OTP Try Again");
				session.setAttribute("id", user.getId());
				return "redirect:/reset-password";
			}
		}
	}
	@Override
	public String addToCart(Long id, HttpSession session, Principal principal) {

	    User user = userDao.findByEmail(principal.getName()).orElseThrow();

	    Product product = productRepository.findById(id).get();

	    CartItem cartItem = new CartItem();

	    cartItem.setProduct(product);
	    cartItem.setUser(user);
	    cartItem.setQuantity(1);

	    itemRepository.save(cartItem);

	    session.setAttribute("success", "Product Added To Cart");

	    return "redirect:/";
	}
	@Override
	public String viewCart(HttpSession session, Principal principal, ModelMap map) {

		User user = userDao.findByEmail(principal.getName()).orElseThrow();

		List<CartItem> items = itemRepository.findByUser(user);

		double total = 0;

		for (CartItem item : items) {
			total = total + (item.getQuantity() * item.getProduct().getPrice());
		}

		map.put("items", items);
		map.put("total", total);

		return "cart";
	}

	@Override
	public String increase(HttpSession session, Long id, ModelMap map) {

	    CartItem cartItem = itemRepository.findById(id).get();

	    cartItem.setQuantity(cartItem.getQuantity() + 1);

	    itemRepository.save(cartItem);

	    return "redirect:/user/cart";
	}

	@Override
	public String decrease(HttpSession session, Long id, ModelMap map) {
	    CartItem cartItem = itemRepository.findById(id).get();

	    if (cartItem.getQuantity() > 1) {
	        cartItem.setQuantity(cartItem.getQuantity() - 1);
	        itemRepository.save(cartItem);
	    }

	    return "redirect:/user/cart";
	}

	@Override
	public String checkout(HttpSession session, Principal principal, ModelMap map) {

	    User user = userDao.findByEmail(principal.getName()).orElseThrow();

	    List<CartItem> items = itemRepository.findByUser(user);

	    double total = 0;

	    for (CartItem item : items) {
	        total += item.getProduct().getPrice() * item.getQuantity();
	    }

	    map.put("items", items);
	    map.put("total", total);
	    map.put("amount", total);
	    map.put("user", user);

	    map.put("userName", user.getName());
	    map.put("userEmail", user.getEmail());
	    map.put("userContact", user.getMobile());

	    map.put("razorpayKeyId", razorpayKeyId);

	    return "checkout";
	}

	@Override
	public String paymentSuccess(String paymentId, String orderId, String signature, String address,
			Principal principal, HttpSession session, ModelMap map) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String viewOrders(Principal principal, HttpSession session, ModelMap map) {

		if (principal == null) {
			return "redirect:/login";
		}

		User user = userDao.findByEmail(principal.getName()).orElseThrow();

		List<Order> orders = orderRepository.findByUser(user);

		map.put("orders", orders);

		return "orders";
	}

	@Override
	public String removeCart(Long id, HttpSession session) {

	    itemRepository.deleteById(id);

	    session.setAttribute("success",
	            "Item Removed From Cart");

	    return "redirect:/user/cart";
	}
	
}