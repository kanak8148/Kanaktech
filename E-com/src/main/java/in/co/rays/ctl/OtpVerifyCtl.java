package in.co.rays.ctl;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import in.co.rays.bean.UserBean;
import in.co.rays.model.BaseModel;
import in.co.rays.model.UserModel;
import in.co.rays.util.EmailBuilder;
import in.co.rays.util.EmailUtility;
import in.co.rays.util.OtpService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/OtpVerifyCtl")
public class OtpVerifyCtl extends BaseCtl {

	private static final long serialVersionUID = 1L;
	private static final Logger log = Logger.getLogger(OtpVerifyCtl.class.getName());

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute(UserRegistrationCtl.SESSION_OTP_EMAIL) == null) {
			response.sendRedirect(request.getContextPath() + "/UserRegistrationCtl");
			return;
		}
		request.getRequestDispatcher(getView()).forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		String email = session == null ? null : (String) session.getAttribute(UserRegistrationCtl.SESSION_OTP_EMAIL);

		if (email == null) {
			response.sendRedirect(request.getContextPath() + "/UserRegistrationCtl");
			return;
		}

		String op = request.getParameter("operation");

		// Request a new OTP
		if ("Resend".equalsIgnoreCase(op)) {
			try {
				UserModel model = new UserModel();
				UserBean bean = model.findByLogin(email);
				if (bean != null) {
					sendOtp(bean, email);
					request.setAttribute("success", "A new OTP has been sent to your email");
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, "OTP resend failed", e);
				request.setAttribute("error", "There was a problem sending the OTP, please try again");
			}
			request.getRequestDispatcher(getView()).forward(request, response);
			return;
		}

		// Verify OTP
		if ("Verify".equalsIgnoreCase(op)) {
			String enteredOtp = request.getParameter("otp");
			OtpService.Result result = OtpService.verify(email, enteredOtp);

			switch (result) {
			case OK:
				try {
					UserModel model = new UserModel();
					UserBean bean = model.findByLogin(email);

					model.activateUser(email);

					if (bean != null) {
						String fullName = bean.getFirstName() + " " + bean.getLastName();
						String html = EmailBuilder.registrationSuccessEmail(fullName, email);
						try {
							EmailUtility.sendMail(email, "Outfit Creation - Registration Successful", html);
						} catch (Exception mailEx) {
							// Account is already active; a failed mail does not roll back registration
							log.log(Level.WARNING, "Success email could not be sent", mailEx);
						}
					}

					session.removeAttribute(UserRegistrationCtl.SESSION_OTP_EMAIL);
					response.sendRedirect(request.getContextPath() + "/LoginCtl?registered=1");
					return;

				} catch (Exception e) {
					log.log(Level.SEVERE, "Account activation failed", e);
					request.setAttribute("error", "Account activation failed, please try again");
				}
				break;

			case WRONG:
				request.setAttribute("error", "Incorrect OTP");
				break;

			case EXPIRED:
				request.setAttribute("error", "OTP has expired, please request a new one");
				break;

			case TOO_MANY_ATTEMPTS:
				request.setAttribute("error", "Too many incorrect attempts, please request a new OTP");
				break;

			case NOT_FOUND:
			default:
				request.setAttribute("error", "OTP not found, please request a new one");
				break;
			}

			request.getRequestDispatcher(getView()).forward(request, response);
			return;
		}

		request.getRequestDispatcher(getView()).forward(request, response);
	}

	private void sendOtp(UserBean bean, String email) throws Exception {
		String otp = OtpService.generateOtp(email);
		String fullName = bean.getFirstName() + " " + bean.getLastName();
		String html = EmailBuilder.otpEmail(fullName, otp, OtpService.getValidMinutes());
		EmailUtility.sendMail(email, "Outfit Creation - Email Verification OTP", html);
	}

	@Override
	public BaseModel getModel() {
		return new UserModel();
	}

	@Override
	public String getView() {
		return "/jsp/OtpVerify.jsp";
	}
}