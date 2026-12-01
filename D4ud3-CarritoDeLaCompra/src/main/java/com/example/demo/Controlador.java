package com.example.demo;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.annotation.JsonCreator.Mode;

import jakarta.servlet.http.HttpSession;

@Controller
public class Controlador {
	
	
	private final RepositorioStockEnTxt repo = new RepositorioStockEnTxt();
	
	@GetMapping("/inicializar")
	public String InicializarRepo(Model model) {
		if(!repo.getAll().isEmpty()) {
			model.addAttribute("error" , "El repo ya tiene contenido");
		}else {
		
			repo.add("Manzanas", 15);
			repo.add("Peras", 10);
			repo.add("Mangos", 25);
			repo.add("Platanos", 35);
			repo.add("Limones", 12);
			repo.add("Maracuyas", 5);
		
		}
		model.addAttribute("stock" , repo.getAll());
		
		return "mostrarRepo";
	}
	
	
	
	@GetMapping("/tienda")
	public String tienda(HttpSession sesion, Model model) {          

	   
	    Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
	    if (carrito == null) {
	        carrito = new HashMap<>();
	        sesion.setAttribute("carrito", carrito);
	    }

	    model.addAttribute("carrito", carrito);                       
	    model.addAttribute("stock", repo.getAll());
	    return "formularioTienda";
	}
	@PostMapping("/tienda")
	public String actualizarCarrito(@RequestParam Map<String, String> params,
	                                HttpSession sesion, Model model) {
		
		Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
		
		if(carrito==null) {
			carrito = new HashMap<>();
			sesion.setAttribute("carrito", carrito);
		}
		for (String fruta : repo.getAll().keySet() ) {              
		    String texto = params.get(fruta);    
		    int cantidad = Integer.parseInt(texto);
		    if(cantidad > repo.getOne(fruta) ) {
		    	cantidad = repo.getOne(fruta);
		    	
		    }
		    if(cantidad < 0 ) {
		    	cantidad = 0;
		    	
		    }
		    
		    carrito.put( fruta , cantidad );            
		}
		
		model.addAttribute("carrito", carrito);
		model.addAttribute("stock" , repo.getAll());
		return "formularioTienda";
	}
	
	@PostMapping("/finalizar")
	public String ComprarCarrito(HttpSession sesion , Model model) {
		boolean hayStock = true;
		Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
		
		if(carrito==null) {
			carrito = new HashMap<>();
			sesion.setAttribute("carrito", carrito);
		}
		
		for(String fruta : carrito.keySet()) {
			if (carrito.get(fruta) > repo.getOne(fruta)) {
				hayStock = false;
			}
		}
		
		if (hayStock) {
			for(String fruta : carrito.keySet()) {
				repo.modify(fruta, repo.getOne(fruta)-carrito.get(fruta));
				
			}
			model.addAttribute("carrito", new HashMap<>(carrito));  
			carrito.clear();                                         
			return "listaCompra";
	}
	
	
		model.addAttribute("error" , "Comprueba algunos de los productos si tiene Stock");
		return "formularioTienda";
	
	
}
}