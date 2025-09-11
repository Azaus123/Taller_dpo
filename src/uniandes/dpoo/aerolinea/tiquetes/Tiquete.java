package uniandes.dpoo.aerolinea.tiquetes;

import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;

public class Tiquete {
	//Creamos los atributos propios de la clase
	private String codigo;
	private int tarifa;
	private boolean usado;
	private Vuelo vuelo; //toca importarlo al estar en otro paquete
	private Cliente clienteComprador; //toca importarla
	
	//Metodos
	//Creamos el constructor
	public Tiquete(String codigo, Vuelo vuelo, Cliente clienteComprador, int tarifa) {
		super();
		this.codigo = codigo;
		this.tarifa = tarifa;
		this.vuelo = vuelo;
		this.clienteComprador = clienteComprador;
		//Agregar al cliente que lo compró
		//Para esto, toca utilizar "this", que se encarga de tomar al objeto que actual
		//this.codigo significa que al objeto actual, en su atributo de codigo, le asignamos este valor
		clienteComprador.agregarTiquete(this);
	}
	//getCliente
	public Cliente getCliente() {
		return clienteComprador;
	}
	//getVuelo
	public Vuelo getVuelo() {
		return vuelo;
	}
	//getCodigo
	public String getCodigo() {
		return codigo;
	}
	//getTarifa
	public int getTarifa(){
		return tarifa;
	}
	//marcarComoUsado()
	public void marcarComoUsado() {
		this.usado = true; //modificamos el atributo
	}
	//esUsado()
	public boolean esUsado() {
		return usado;
	}
	

}
