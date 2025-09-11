package uniandes.dpoo.aerolinea.modelo;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifasTemporadaAlta;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifasTemporadaBaja;
import uniandes.dpoo.aerolinea.persistencia.CentralPersistencia;
import uniandes.dpoo.aerolinea.persistencia.IPersistenciaAerolinea;
import uniandes.dpoo.aerolinea.persistencia.IPersistenciaTiquetes;
import uniandes.dpoo.aerolinea.persistencia.TipoInvalidoException;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

/**
 * En esta clase se organizan todos los aspectos relacionados con una Aerolínea.
 * 
 * Por un lado, esta clase cumple un rol central como estructurador para todo el resto de elementos: directa o indirectamente, todos están contenidos y se pueden acceder a
 * través de la clase Aerolínea.
 * 
 * Por otro lado, esta clase implementa algunas funcionalidades adicionales a su rol como estructurador, para lo cual se apoya en las otras clases que hacen parte del
 * proyecto.
 */
public class Aerolinea
{
    /**
     * Una lista con los aviones de los que dispone la aerolínea
     */
    private List<Avion> aviones;

    /**
     * Un mapa con las rutas que cubre la aerolínea.
     * 
     * Las llaves del mapa son el código de la ruta, mientras que los valores son las rutas
     */
    private Map<String, Ruta> rutas;

    /**
     * Una lista de los vuelos programados por la aerolínea
     */
    private List<Vuelo> vuelos;

    /**
     * Un mapa con los clientes de la aerolínea.
     * 
     * Las llaves del mapa son los identificadores de los clientes, mientras que los valores son los clientes
     */
    private Map<String, Cliente> clientes;

    /**
     * Construye una nueva aerolínea con un nombre e inicializa todas las contenedoras con estructuras vacías
     */
    public Aerolinea( )
    {
    	//No es necesario ponerle this ya que no recibe parametros que
    	//tenga el mismo nombre que los atributos
    	//por lo que java entiende que se refiere a los atributos a modificar
        aviones = new LinkedList<Avion>( );
        rutas = new HashMap<String, Ruta>( );
        vuelos = new LinkedList<Vuelo>( );
        clientes = new HashMap<String, Cliente>( );
    }

    // ************************************************************************************
    //
    // Estos son los métodos que están relacionados con la manipulación básica de los atributos
    // de la aerolínea (consultar, agregar)
    //
    // ************************************************************************************

    /**
     * Agrega una nueva ruta a la aerolínea
     * @param ruta
     */
    public void agregarRuta( Ruta ruta )
    {
        this.rutas.put( ruta.getCodigoRuta( ), ruta );
    }

    /**
     * Agrega un nuevo avión a la aerolínea
     * @param avion
     */
    public void agregarAvion( Avion avion )
    {
        this.aviones.add( avion );
    }

    /**
     * Agrega un nuevo cliente a la aerolínea
     * @param cliente
     */
    public void agregarCliente( Cliente cliente )
    {
        this.clientes.put( cliente.getIdentificador( ), cliente );
    }

    /**
     * Verifica si ya existe un cliente con el identificador dado
     * @param identificadorCliente
     * @return Retorna true si ya existía un cliente con el identificador, independientemente de su tipo
     */
    public boolean existeCliente( String identificadorCliente )
    {
        return this.clientes.containsKey( identificadorCliente );
    }

    /**
     * Busca el cliente con el identificador dado
     * @param identificadorCliente
     * @return Retorna el cliente con el identificador, o null si no existía
     */
    public Cliente getCliente( String identificadorCliente )
    {
        return this.clientes.get( identificadorCliente );
    }

    /**
     * Retorna todos los aviones de la aerolínea
     * @return
     */
    public Collection<Avion> getAviones( )
    {
        return aviones;
    }

    /**
     * Retorna todas las rutas disponibles para la aerolínea
     * @return
     */
    public Collection<Ruta> getRutas( )
    {
        return rutas.values( );
    }

    /**
     * Retorna la ruta de la aerolínea que tiene el código dado
     * @param codigoRuta El código de la ruta buscada
     * @return La ruta con el código, o null si no existe una ruta con ese código
     */
    public Ruta getRuta( String codigoRuta )
    {
        return rutas.get( codigoRuta );
    }

    /**
     * Retorna todos los vuelos de la aerolínea
     * @return
     */
    public Collection<Vuelo> getVuelos( )
    {
        return vuelos;
    }

    /**
     * Busca un vuelo dado el código de la ruta y la fecha del vuelo.
     * @param codigoRuta
     * @param fechaVuelo
     * @return Retorna el vuelo que coincide con los parámetros dados. Si no lo encuentra, retorna null.
     */
    public Vuelo getVuelo( String codigoRuta, String fechaVuelo )
    {
        // TODO implementar
    	Ruta ruta = getRuta(codigoRuta);
    	Vuelo vuelo_encontrado = null;
    	if (!ruta.equals(null)) {
    	for(Vuelo vuelo: getVuelos()) {
    		if ((vuelo.getRuta() == ruta) && (vuelo.getFecha().equals(fechaVuelo))){
    			vuelo_encontrado = vuelo;
    			break;
    		} 
    	}
    	}
        return vuelo_encontrado;
    }

    /**
     * Retorna todos los clientes de la aerolínea
     * @return
     */
    public Collection<Cliente> getClientes( )
    {
        return clientes.values( );
    }

    /**
     * Retorna todos los tiquetes de la aerolínea, los cuales se recolectan vuelo por vuelo
     * @return
     */
    public Collection<Tiquete> getTiquetes( )
    {
    	Collection<Tiquete> listado_tics = new ArrayList<Tiquete>();
        // TODO implementar
    	for(Vuelo v: getVuelos()) {
    		//se usa .addAll ya que este metodo
    		//agrega todos los elementos de la collection a la coleccion actual
    		listado_tics.addAll(v.getTiquetes());
    	}
        return listado_tics;

    }

    // ************************************************************************************
    //
    // Estos son los métodos que están relacionados con la persistencia de la aerolínea
    //
    // ************************************************************************************

    /**
     * Carga toda la información de la aerolínea a partir de un archivo
     * @param archivo El nombre del archivo.
     * @param tipoArchivo El tipo del archivo. Puede ser CentralPersistencia.JSON o CentralPersistencia.PLAIN.
     * @throws TipoInvalidoException Se lanza esta excepción si se indica un tipo de archivo inválido
     * @throws IOException Lanza esta excepción si hay problemas leyendo el archivo
     * @throws InformacionInconsistenteException Lanza esta excepción si durante la carga del archivo se encuentra información que no es consistente
     */
    public void cargarAerolinea( String archivo, String tipoArchivo ) throws TipoInvalidoException, IOException, InformacionInconsistenteException
    {
    	IPersistenciaAerolinea cargador = CentralPersistencia.getPersistenciaAerolinea( tipoArchivo );
        cargador.cargarAerolinea( archivo, this );
    }

    /**
     * Salva la información de la aerlínea en un archivo
     * @param archivo El nombre del archivo.
     * @param tipoArchivo El tipo del archivo. Puede ser CentralPersistencia.JSON o CentralPersistencia.PLAIN.
     * @throws TipoInvalidoException Se lanza esta excepción si se indica un tipo de archivo inválido
     * @throws IOException Lanza esta excepción si hay problemas escribiendo en el archivo
     */
    public void salvarAerolinea( String archivo, String tipoArchivo ) throws TipoInvalidoException, IOException
    {
        // TODO implementar
    	IPersistenciaAerolinea cargador = CentralPersistencia.getPersistenciaAerolinea( tipoArchivo );
        cargador.salvarAerolinea( archivo, this );
    }

    /**
     * Carga toda la información de sobre los clientes y tiquetes de una aerolínea a partir de un archivo
     * @param archivo El nombre del archivo.
     * @param tipoArchivo El tipo del archivo. Puede ser CentralPersistencia.JSON o CentralPersistencia.PLAIN.
     * @throws TipoInvalidoException Se lanza esta excepción si se indica un tipo de archivo inválido
     * @throws IOException Lanza esta excepción si hay problemas leyendo el archivo
     * @throws InformacionInconsistenteException Lanza esta excepción si durante la carga del archivo se encuentra información que no es consistente con la información de la
     *         aerolínea
     */
    public void cargarTiquetes( String archivo, String tipoArchivo ) throws TipoInvalidoException, IOException, InformacionInconsistenteException
    {
        IPersistenciaTiquetes cargador = CentralPersistencia.getPersistenciaTiquetes( tipoArchivo );
        cargador.cargarTiquetes( archivo, this );
    }

    /**
     * Salva la información de la aerlínea en un archivo
     * @param archivo El nombre del archivo.
     * @param tipoArchivo El tipo del archivo. Puede ser CentralPersistencia.JSON o CentralPersistencia.PLAIN.
     * @throws TipoInvalidoException Se lanza esta excepción si se indica un tipo de archivo inválido
     * @throws IOException Lanza esta excepción si hay problemas escribiendo en el archivo
     */
    public void salvarTiquetes( String archivo, String tipoArchivo ) throws TipoInvalidoException, IOException
    {
        IPersistenciaTiquetes cargador = CentralPersistencia.getPersistenciaTiquetes( tipoArchivo );
        cargador.salvarTiquetes( archivo, this );
    }

    // ************************************************************************************
    //
    // Estos son los métodos que están relacionados con funcionalidades interesantes de la aerolínea
    //
    // ************************************************************************************

    /**
     * Agrega un nuevo vuelo a la aerolínea, para que se realice en una cierta fecha, en una cierta ruta y con un cierto avión.
     * 
     * Este método debe verificar que el avión seleccionado no esté ya ocupado para otro vuelo en el mismo intervalo de tiempo del nuevo vuelo. No es necesario verificar que
     * se encuentre en el lugar correcto (origen del vuelo).
     * 
     * @param fecha La fecha en la que se realizará el vuelo
     * @param codigoRuta La ruta que cubirá el vuelo
     * @param nombreAvion El nombre del avión que realizará el vuelo
     * @throws Exception Lanza esta excepción si hay algún problema con los datos suministrados
     */
    public void programarVuelo( String fecha, String codigoRuta, String nombreAvion ) throws Exception
    {
        // TODO Implementar el método
    	//Paso 1: Verificar si hay un problema con los datos
    	
    	//Una fecha esta mal si su formato noo es YYYY-MM-DD
    	//Es decir, si no tiene 10 caracteres
    	
    	//Un codigoRuta esta mal si no se encuentra en el registro
    	//rutas es un mapa cuyas llaves son codigos de rutas y su valor asociado son rutas
    	//Por lo que si el codigoRuta no se encuentra en esas llaves, no existe
    	
    	//El nombre de un avion debe estar en el registro
    	List<String> nombre_aviones = new ArrayList<String>();
    	for(Avion av : getAviones()) {
    		nombre_aviones.add(av.getNombre());
    	}
    	if((fecha.length() != 10) || rutas.containsKey(codigoRuta)==false || nombre_aviones.contains(nombreAvion)==false) {
    		throw new Exception();
    	}
    	//Saber si el avion a utilizar no esta ocupado
    	//Que un avion este ocupado en ese tiempo indica que ese mismo avion en ese mismo tiempo esta ocupado
    	//Es decir, esta realizando otro vuelo
    	//Paso 1: Encontrar al avion
    	Avion avion_encontrado = null;
    	for(Avion av: getAviones()) {
    		if(av.getNombre().equals(nombreAvion)) {
    			avion_encontrado = av;
    			break;
    		}
    	}
    	//Paso 2: Buscar todos los vuelos que realiza ese avion en esa fecha
    	//Para eso toca iterar sobre los vuelos con esas caracteristicas
    	Ruta ruta_encontrada = getRuta(codigoRuta);
    	LocalTime h_inicio_re = LocalTime.parse( ruta_encontrada.getHoraSalida());  
		LocalTime h_fin_re = LocalTime.parse(ruta_encontrada.getHoraLlegada());
		
    	for(Vuelo v : getVuelos()) {
    		//Si paso en el mismo dia, no sabemos a qué hora
    		if (v.getAvion().equals(avion_encontrado) && v.getFecha().equals(fecha)) {
    			//Tomamos las horas de inicio y de fin del vuelo que estamos leyendo
    			//Si esas horas de inicio y fin escogidas se solapan con las de ruta_encontrada, no se puede
    			//Sé que se solapan si h_inicio <= h_inicio_rut_encontrada <= h_fin (11:00 y las 13, están las 12:00
    			//O si h_inicio <= h_inicio_rut_encontrada <= h_fin 
    			//Para esto, en vez de hacerlo directo, se puede hacer con una libreria
    			 LocalTime h_inicio = LocalTime.parse( v.getRuta().getHoraSalida());  
    			 LocalTime h_fin = LocalTime.parse( v.getRuta().getHoraLlegada());
    		     // Verificar si está en el rango
    		     if (h_inicio_re.isAfter(h_inicio) && h_inicio_re.isBefore(h_fin) || h_fin_re.isAfter(h_inicio) && h_fin_re.isBefore(h_fin)) {
    		    	 throw new Exception();
  
    		}
    		}
    	}
    	
    	
    	//Crear un nuevo vuelo en caso que no haya problema
    
    	Vuelo nuevo_vuelo = new Vuelo(rutas.get(codigoRuta), fecha,avion_encontrado);
    	vuelos.add(nuevo_vuelo);
    	
    	
    	
    }

    /**
     * Vende una cierta cantidad de tiquetes para un vuelo, verificando que la información sea correcta.
     * 
     * Los tiquetes deben quedar asociados al vuelo y al cliente.
     * 
     * Según la fecha del vuelo, se deben usar las tarifas de temporada baja (enero a mayo y septiembre a noviembre) o las de temporada alta (el resto del año).
     * 
     * @param identificadorCliente El identificador del cliente al cual se le venden los tiquetes
     * @param fecha La fecha en la que se realiza el vuelo para el que se van a vender los tiquetes
     * @param codigoRuta El código de la ruta para el que se van a vender los tiquetes
     * @param cantidad La cantidad de tiquetes que se quieren comprar
     * @return El valor total de los tiquetes vendidos
     * @throws VueloSobrevendidoException Se lanza esta excepción si no hay suficiente espacio en el vuelo para todos los pasajeros
     * @throws Exception Se lanza esta excepción para indicar que no se pudieron vender los tiquetes por algún otro motivo
     */
    public int venderTiquetes( String identificadorCliente, String fecha, String codigoRuta, int cantidad ) throws VueloSobrevendidoException, Exception
    {
        // TODO Implementar el método
    	int valor_despues = 0;
    	int valor_antes = 0;
    	
    	try {
        	Cliente c1 = clientes.get(identificadorCliente);
        	//Valor antes
        	valor_antes = c1.calcularValorTotalTiquetes();
        	Vuelo vev = getVuelo(codigoRuta, fecha);
        	String temporada_baja = "01,02,03,04,05,09,10,11";
        	CalculadoraTarifas calc = new CalculadoraTarifasTemporadaAlta();
        	if (temporada_baja.contains(fecha.substring(5, 7))) {
            	calc = new CalculadoraTarifasTemporadaBaja();
        	}
        	if (vev.getTiquetes().size() + cantidad > vev.getAvion().getCapacidad()) {
        		throw new VueloSobrevendidoException(vev);
        	}
        	vev.venderTiquetes(c1, calc, cantidad);
        	valor_despues = c1.calcularValorTotalTiquetes();
    		
    	}
    	catch(Exception e){
    		System.out.println("No se pudo realizar la transacción");
    	}

    	
        return valor_despues - valor_antes;
    }

    /**
     * Registra que un cierto vuelo fue realizado
     * @param fecha La fecha del vuelo
     * @param codigoRuta El código de la ruta que recorrió el vuelo
     */
    public void registrarVueloRealizado( String fecha, String codigoRuta )
    {
        // TODO Implementar el método
    	Vuelo vev = getVuelo(codigoRuta, fecha);
    	//Entiendo que registrar es que los tiquetes se hayan usado
    	for(Tiquete t1 : vev.getTiquetes()) {
    		t1.marcarComoUsado();
    	}    	
    	
    }

    /**
     * Calcula cuánto valen los tiquetes que ya compró un cliente dado y que todavía no ha utilizado
     * @param identificadorCliente El identificador del cliente
     * @return La suma de lo que pagó el cliente por los tiquetes sin usar
     */
    public String consultarSaldoPendienteCliente( String identificadorCliente )
    {
        // TODO Implementar el método
    	//obtener al cliente
    	Cliente c1 = clientes.get(identificadorCliente);
    	//retornar el metodo
    	int precio = c1.calcularValorTotalTiquetes();
        return Integer.toString(precio);
    }

}
