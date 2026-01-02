package com.nicoselomin.urlshortener;

import com.nicoselomin.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private static final String ERROR = "error";
    private static final String REDIRECT_HOME = "redirect:/";

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("urls", urlService.getAllUrls());
        return "index";
    }

    @PostMapping("/shorten")
    public String shortenUrl(
            @RequestParam("url") String originalUrl,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (!isValidUrl(originalUrl)) {
                redirectAttributes.addFlashAttribute(ERROR, "Please enter a valid URL");
                return REDIRECT_HOME;
            }

            var url = urlService.shortenUrl(originalUrl);
            var baseUrl = getBaseUrl(request);
            var shortUrl = String.format("%s/%s", baseUrl, url.getShortCode());

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("shortUrl", shortUrl);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ERROR, "Something went wrong");
        }

        return REDIRECT_HOME;
    }

    @GetMapping("/{shortCode}")
    public String redirectToOriginalUrl(@PathVariable String shortCode) {
        var originalUrl = urlService.getOrinalUrl(shortCode);
        return originalUrl.map(url -> "redirect:" + url.getOriginalUrl())
                .orElse(REDIRECT_HOME);
    }

    @PostMapping("/delete/{id}")
    public String deleteUrl(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            urlService.deleteUrl(id);
            redirectAttributes.addFlashAttribute("message", "URL deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(ERROR, "Failed to delete URL");
        }
        return REDIRECT_HOME;
    }

    private String getBaseUrl(HttpServletRequest request) {
        return String.format("%s://%s:%s", request.getScheme(), request.getServerName(), request.getServerPort());
    }

    private boolean isValidUrl(String url) {
        return Objects.nonNull(url) && (url.startsWith("http://") || url.startsWith("https://"));
    }
}