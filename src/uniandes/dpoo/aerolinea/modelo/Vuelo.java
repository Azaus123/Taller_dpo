package uniandes.dpoo.aerolinea.modelo;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.tiquetes.GeneradorTiquetes;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

public class Vuelo {
	//Esta clase utiliza a la clase Avion
	//A la clase ruta
	//Y a la clase tiquetes
	
	//Definimos el atributo propio de la clase
	private String fecha;
	//Definimos el resto de atributos
	//Para el constructor:
	private Ruta ruta;
	private Avion avion;
	
	private Map<String,Tiquete> tiquetes; //es un mapa de tiquetes donde las llaves son el codigo del tiquete y el valor asociado es el tiquete
	//private Cliente cliente;
	//private CalculadoraTarifas calculadora;
	//private int Cantidad;

	
	
	//Definimos los metodos
	//Constructor
	public Vuelo(Ruta ruta,String fecha,  Avion avion) {
		super();
		this.fecha = fecha;
		this.ruta = ruta;
		this.avion = avion;
		//El constructor inicializa tambien el mapa de tiquetes vendidos
		//Pero lo deja vacio
		//Creamos un nuevo mapa de hash
		//Donde las llaves son el codigo del tiquete
		//Y el valor asociado es el tiquete como tal
		this.tiquetes = new HashMap<String,Tiquete>();
	}
	//getRuta
	public Ruta getRuta() {
		return ruta;
	}
	//getFecha
	public String getFecha() {
		return fecha;
	}
	//getAvion
	public Avion getAvion() {
		return avion;
	}	
	//getTiquetes
	//Es necesario retornar una collecion de tiquetes
	public Collection<Tiquete> getTiquetes(){
		//Las llaves son codigos
		//Los valores son tiquetes
		//Luego toca retornar los valores del mapa
		return tiquetes.values();
	}
	//venderTiquetes
	public int venderTiquetes(Cliente cliente, CalculadoraTarifas calculadora, int cantidad) throws VueloSobrevendidoException {
		//Debemos modificar al vuelo actual: this
		//No podemos crear otro vuelo debido a que no estariamos editando al vuelo actual
		
		//Se lanza VueloSobrevendidoException
		//Si no hay suficiente espacio en el vuelo para todos los pasajeros
		
		//La cantidad de vuelos que podemos vender esta limitada por
		//La capacidad del avion
		//Los tiquetes que ya he vendido
		
		//Obtenemos la capacidad total del avion
		int capacidad_avion = getAvion().getCapacidad();
		//Obtenemos los vuelos que ya hemos vendido
		//Este será el tamaño de la colección de tiquetes vendidos
		int num_vuelos_vendidos = getTiquetes().size();
		
		//Lanzamos la exception si queremos superar la capacidad del avion
		if ((num_vuelos_vendidos + cantidad)>capacidad_avion) {
			//Lanzamos la excepcion
			//Aunque la excepcion pide un vuelo
			//Pero justamente en esta funcion estamos definiendo al vuelo
			//Por lo que toca pasarle "this": el vuelo actual que estamos construyendo
			throw new VueloSobrevendidoException(this);
		}
		//De lo contrario
		//Vendemos los tiquetes
		//Paso 1: Calcular el precio por tiquete
		//Para esto, llamamos a la calculadora
		//Pero la calculadora nos pide un vuelo, le damos el actual:this
		int precio_por_tiquete = calculadora.calcularTarifa(this, cliente);

		//Paso 2: Crear un for para vender todos los tiquetes
		for(int i = 0; i<cantidad;i++) {
			//Paso 3: generar el tiquete
			Tiquete tick = GeneradorTiquetes.generarTiquete(this, cliente,precio_por_tiquete );
			//Paso 4: registrar la venta del tiquete
			GeneradorTiquetes.registrarTiquete(tick);
			//Paso 5: dejar registrado en el mapa al nuevo tiquete
			//No debemos preocuparnos por asociado al tiquete con el cliente
			//Debido a que al crear un nuevo tiquete ya hacemos esto
			//Por tanto, solo debemos agregar al codigo con su tiquete al mapa
			tiquetes.put(tick.getCodigo(), tick);			
		}
		//Paso 6: Retornar el valor total de los tiquetes vendidos
		int valor_total = cantidad*precio_por_tiquete;
		return valor_total;
					
		
	}
	//equals
	//Todos somos hijos de papá object, incluso los vuelos
	public boolean equals(Object obj) {
		//en suma, lo que queremos hacer es si un vuelo es igual a otro
		// para seleccionar al vuelo actual siempre es this
		// entonces obj.equals(this) se encarga de comparar el objeto pasado por parametros con el actual
		return obj.equals(this); 
		
	}
	

}
