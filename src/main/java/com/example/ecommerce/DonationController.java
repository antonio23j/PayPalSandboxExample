package com.example.ecommerce;

import ch.qos.logback.core.model.Model;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/donation")
@RequiredArgsConstructor
public class DonationController {

    private final PayPalService payPalService;

    private final DonationRepository donationRepository;

    @GetMapping
    public String showDonationForm() {
        return "donate"; // looks for templates/donate.html
    }

    @PostMapping("/pay")
    public String pay(@RequestParam("amount") Double amount,
                      @RequestParam(value = "name", required = false) String name, Model model) {
        try {
            String cancelUrl = "http://localhost:8080/donation/cancel";
            String successUrl = "http://localhost:8080/donation/success";

            Payment payment = payPalService.createPayment(amount, "USD", "Donation Payment", cancelUrl, successUrl);
            for (Links link : payment.getLinks()) {
                if (link.getRel().equals("approval_url")) {
                    return "redirect:" + link.getHref();
                }
            }
        } catch (PayPalRESTException e) {
            e.printStackTrace();
        }
        return "redirect:/donation/error";
    }

    @GetMapping("/success")
    public String success(@RequestParam("paymentId") String paymentId,
                          @RequestParam("PayerID") String payerId, org.springframework.ui.Model model) {
        try {
            Payment payment = payPalService.executePayment(paymentId, payerId);
            if (payment.getState().equals("approved")) {
                Donation donation = new Donation();
                donation.setDonorName(payment.getPayer().getPayerInfo().getFirstName());
                donation.setAmount(Double.parseDouble(payment.getTransactions().get(0).getAmount().getTotal()));
                donation.setCurrency(payment.getTransactions().get(0).getAmount().getCurrency());
                donation.setStatus("SUCCESS");
                donationRepository.save(donation);
                model.addAttribute("message", "Thank you! Your donation was successful.");
                return "success";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        model.addAttribute("message", "Payment failed!");
        return "success";
    }

}
