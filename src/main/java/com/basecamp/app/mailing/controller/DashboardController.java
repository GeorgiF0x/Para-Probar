package com.basecamp.app.mailing.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@Controller
public class DashboardController {

  private static final String SESSION_EXCEL_PATH = "UPLOADED_EXCEL_PATH";
  private static final Set<String> ALLOWED_EXT = Set.of("xlsx", "xls");

  @GetMapping("/")
  public String dashboard(HttpSession session, Model model,
                          @RequestParam(value = "msg", required = false) String msg,
                          @RequestParam(value = "err", required = false) String err) {

    String excelPath = (String) session.getAttribute(SESSION_EXCEL_PATH);
    model.addAttribute("hasExcel", excelPath != null && !excelPath.isBlank());
    model.addAttribute("excelPath", excelPath);
    model.addAttribute("msg", msg);
    model.addAttribute("err", err);
    model.addAttribute("title", "Dashboard - Excel Actions");

    return "dashboard";
  }

  @PostMapping("/upload")
  public String uploadExcel(@RequestParam("file") MultipartFile file, HttpSession session) {
    if (file == null || file.isEmpty()) {
      return "redirect:/?err=Selecciona%20un%20fichero%20Excel%20(.xlsx%20o%20.xls)";
    }

    String filename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
    String ext = getExtensionLower(filename);

    if (!ALLOWED_EXT.contains(ext)) {
      return "redirect:/?err=Formato%20no%20válido.%20Usa%20.xlsx%20o%20.xls";
    }

    try {
      Path tmp = Files.createTempFile("excel-actions-", "-" + filename);
      file.transferTo(tmp);
      session.setAttribute(SESSION_EXCEL_PATH, tmp.toAbsolutePath().toString());
      return "redirect:/?msg=Excel%20cargado%20correctamente";
    } catch (IOException e) {
      return "redirect:/?err=No%20se%20pudo%20guardar%20el%20Excel";
    }
  }

  @PostMapping("/actions/birthday")
  public String runBirthdayAction(HttpSession session) {
    String excelPath = (String) session.getAttribute(SESSION_EXCEL_PATH);
    if (excelPath == null || excelPath.isBlank()) {
      return "redirect:/?err=Primero%20carga%20un%20Excel%20antes%20de%20ejecutar%20acciones";
    }

    // Paso 2: aquí leeremos filas y prepararemos emails (preview)
    return "redirect:/?msg=Acción%20'Felicitar%20cumpleaños'%20(aún%20sin%20procesar)%20—%20Paso%202";
  }

  @PostMapping("/actions/reminders")
  public String runRemindersAction(HttpSession session) {
    String excelPath = (String) session.getAttribute(SESSION_EXCEL_PATH);
    if (excelPath == null || excelPath.isBlank()) {
      return "redirect:/?err=Primero%20carga%20un%20Excel%20antes%20de%20ejecutar%20acciones";
    }

    // Acción futura
    return "redirect:/?msg=Acción%20'Recordatorio%20clientes'%20—%20pendiente%20de%20implementar";
  }

  private static String getExtensionLower(String filename) {
    int dot = filename.lastIndexOf('.');
    if (dot < 0 || dot == filename.length() - 1) return "";
    return filename.substring(dot + 1).toLowerCase();
  }
}