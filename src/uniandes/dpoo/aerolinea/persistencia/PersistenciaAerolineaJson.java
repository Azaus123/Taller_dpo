package uniandes.dpoo.aerolinea.persistencia;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.Iterator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


import uniandes.dpoo.aerolinea.exceptions.AeropuertoDuplicadoException;
import uniandes.dpoo.aerolinea.exceptions.ClienteRepetidoException;
import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteCorporativo;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteNatural;
//Traemos todos los especiales
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.Vuelo;





public class PersistenciaAerolineaJson implements IPersistenciaAerolinea {
	//establecemos parametros generales
	
	//Para aviones
	private static final String NOMBRE = "nombre";
	private static final String CAPACIDAD = "capacidad";
	
	//Para las rutas
	private static final String ORIGEN = "origen";
	private static final String DESTINO = "destino";
    private static final String HORA_SALIDA = "horaSalida";
    private static final String HORA_LLEGADA = "horaLlegada";
    private static final String CODIGO_RUTA = "codigoRuta";
    private static final String CODIGO = "codigo";
    private static final String NOMBRE_CIUDAD = "nombre_ciudad";
    private static final String LATITUD = "latitud";
    private static final String LONGITUD = "longitud";





	
	//para los vuelos
	
    private static final String FECHA = "fecha";
    private static final String NOMBRE_AVION = "nombre_avion";

    
    
    //Para los clientes
    private static final String NOMBRE_CLIENTE = "nombre";
    private static final String TIPO_CLIENTE = "tipoCliente";

	@Override
    public void cargarAerolinea( String archivo, Aerolinea aerolinea ) throws IOException, InformacionInconsistenteException
    {
        String jsonCompleto = new String( Files.readAllBytes( new File( archivo ).toPath( ) ) );
        JSONObject raiz = new JSONObject( jsonCompleto );

        cargarAviones( aerolinea, raiz.getJSONArray( "aviones" ) );
        try {
			cargarRutas( aerolinea, raiz.getJSONArray( "rutas" ) );
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (AeropuertoDuplicadoException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        cargarVuelos( aerolinea, raiz.getJSONArray( "vuelos" ) );
        cargarClientes( aerolinea, raiz.getJSONArray( "clientes" ) );
        
       
    }

    /**
     * Salva en un archivo toda la información sobre los clientes y los tiquetes vendidos por la aerolínea
     * @param archivo La ruta al archivo donde debe quedar almacenada la información
     * @param aerolinea La aerolínea que tiene la información que se quiere almacenar
     * @throws IOException Se lanza esta excepción si hay problemas escribiendo el archivo
     */
	
	
    @Override
    public void salvarAerolinea(String archivo, Aerolinea aerolinea) 
		// TODO Auto-generated method stub
    {
        JSONObject jobject = new JSONObject( );
        
        salvarAviones( aerolinea,jobject );
        salvarRutas( aerolinea,jobject );
        salvarVuelos( aerolinea,jobject );
        salvarClientes( aerolinea,jobject );


        // Escribir la estructura JSON en un archivo
        PrintWriter pw = null;
		try {
			pw = new PrintWriter( archivo );
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        jobject.write( pw, 2, 0 );
        pw.close( );
    }
    
    //Crear las funciones que cargan la informacion
    //Funcion 1: cargarAviones
    
    private void cargarAviones( Aerolinea aerolinea, JSONArray jAviones )  
    {
        int numAviones = jAviones.length( );
        for( int i = 0; i < numAviones; i++ )
        {
        	//Obtenemos al avion i
            JSONObject avion = jAviones.getJSONObject( i );
            //Sacamos la informacion de sus atributos
    		String nombre = avion.getString(NOMBRE); //tomar el nombre
    		int capacidad = avion.getInt(CAPACIDAD);
    		//Crear un nuevo avion
    		Avion nuevo = new Avion(nombre,capacidad);
    		//Lo agregamos
    		aerolinea.agregarAvion(nuevo);
            
    }
    }
    //Funcion 2:cargarRutas
    private void cargarRutas( Aerolinea aerolinea, JSONArray jRutas ) throws AeropuertoDuplicadoException  
    {
        int numRutas = jRutas.length( );
        for( int i = 0; i < numRutas; i++ )
        {
        	//Obtenemos la ruta i
            JSONObject ruta = jRutas.getJSONObject( i );
            //Obtenemos la llave, el codigo de la ruta
            String codigo = ruta.keys().next();         

            //Obtenemos la informacion de la ruta
            JSONObject rutaDetalle = ruta.getJSONObject(codigo);
            //Obtenemos sus atributos
            String h_salida = rutaDetalle.getString(HORA_SALIDA);
            String h_llegada = rutaDetalle.getString(HORA_LLEGADA);
            String codigo_ruta = rutaDetalle.getString(CODIGO_RUTA);
            
            //Ahora toca tomar a los AEROPUERTOS de origen y de destino
            
            JSONObject origenJson = rutaDetalle.getJSONObject(ORIGEN);
            String nombreOrigen = origenJson.getString(NOMBRE);
            String codigoOrigen = origenJson.getString(CODIGO);
            String nombreCiudadOrigen = origenJson.getString(NOMBRE_CIUDAD);
            double latitudOrigen = origenJson.getDouble(LATITUD);
            double longitudOrigen = origenJson.getDouble(LONGITUD);
            Aeropuerto origen = null;
			try {
				origen = new Aeropuerto(nombreOrigen, codigoOrigen,nombreCiudadOrigen,latitudOrigen,longitudOrigen);
			} catch (AeropuertoDuplicadoException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            
            //Obtener del aeropuerto destino
            JSONObject destinoJson = rutaDetalle.getJSONObject(DESTINO);
            String nombreDestino = destinoJson.getString(NOMBRE);
            String codigoDestino = destinoJson.getString(CODIGO);
            String nombreCiudadDestino = destinoJson.getString(NOMBRE_CIUDAD);
            double latitudDestino = destinoJson.getDouble(LATITUD);
            double longitudDestino = destinoJson.getDouble(LONGITUD);
            Aeropuerto destino = null;
            
            try {
				destino = new Aeropuerto(nombreDestino, codigoDestino,nombreCiudadDestino,latitudDestino,longitudDestino);
			} catch (AeropuertoDuplicadoException e) {
				// TODO Auto-generated catch blockS
				e.printStackTrace();
			}
            
            Ruta rut = new Ruta(origen,destino,h_salida, h_llegada,codigo_ruta);
            aerolinea.agregarRuta(rut);
            
    }
    }
    //Funcion 3:cargarVuelos
    private void cargarVuelos( Aerolinea aerolinea, JSONArray jVuelos )  
    {
        int numVuelos = jVuelos.length( );
        for( int i = 0; i < numVuelos; i++ )
        {
        	//Obtenemos al vuelo i
            JSONObject vuelo = jVuelos.getJSONObject( i );
            //Sacamos la informacion de sus atributos
    		String fecha = vuelo.getString(FECHA); //tomar la fecha
    		String codigo_ruta = vuelo.getString(CODIGO_RUTA);
    		String nombre_avion = vuelo.getString(NOMBRE_AVION);
    		try {
				aerolinea.programarVuelo(fecha, codigo_ruta, nombre_avion);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            
    }
    }
//Funcion 4:cargarClientes, ya hecha:
    private void cargarClientes( Aerolinea aerolinea, JSONArray jClientes ) throws ClienteRepetidoException
    {
        int numClientes = jClientes.length( );
        for( int i = 0; i < numClientes; i++ )
        {
            JSONObject cliente = jClientes.getJSONObject( i );
            String tipoCliente = cliente.getString( TIPO_CLIENTE );
            Cliente nuevoCliente = null;
            // En las siguientes líneas se utilizan dos estrategias para implementar la carga de objetos: en la primera estrategia, la carga de los objetos
            // lo hace alguien externo al objeto que se carga; en la segunda estrategia, los objetos saben cargarse.
            // En general es una mala idea mezclar las dos estrategias: acá lo hacemos para ilustrar las dos posibilidades y mostrar las ventajas y desventajas de cada una.
            // Lo que sí es recomendable es seleccionar una estrategia y usarla consistentemente para cargar y salvar.
            if( ClienteNatural.NATURAL.equals( tipoCliente ) )
            {
                // 1. En esta estrategia, en ESTA clase se realiza todo lo que tiene que ver con cargar objetos de la clase ClienteNatural
                // Al revisar el código de la clase ClienteNatural, no hay nada que tenga que ver con cargar o salvar.
                // En este caso, la persistencia es una preocupación transversal de la que no se ocupa la clase ClienteNatural
                String nombre = cliente.getString( NOMBRE_CLIENTE );
                nuevoCliente = new ClienteNatural( nombre );
            }
            else
            {
                // 2. En esta estrategia, en la clase ClienteCorporativo se realiza una parte de lo que tiene que ver con cargar objetos de la clase ClienteCorporativo.
                // La clase ClienteCorporativo tiene un método para cargar y otro para salvar.
                // En este caso, la persistencia es una preocupación de la cual se ocupa la clase ClienteCorporativo
                nuevoCliente = ClienteCorporativo.cargarDesdeJSON( cliente );
            }
            if( !aerolinea.existeCliente( nuevoCliente.getIdentificador( ) ) )
                aerolinea.agregarCliente( nuevoCliente );
            else
                throw new ClienteRepetidoException( nuevoCliente.getTipoCliente( ), nuevoCliente.getIdentificador( ) );
        }
    }
    
//Ahora quedan las funciones que salvan la informacion
//Funcion 5:salvarAviones
    private void salvarAviones( Aerolinea aerolinea, JSONObject jobject )
    {
        JSONArray jAviones = new JSONArray( );
        for( Avion avion : aerolinea.getAviones() )
        {
        	JSONObject jAvion = new JSONObject( );
        	jAvion.put( NOMBRE_AVION, avion.getNombre() );
        	jAvion.put( CAPACIDAD, avion.getCapacidad() );
        	jAviones.put( jAvion );
        }

        jobject.put( "aviones", jAviones );
    }
    
  //Funcion 6:salvarRutas
    private void salvarRutas( Aerolinea aerolinea, JSONObject jobject )
    {
    	//debe ser un object ya que es un diccionario
        JSONObject jRutas = new JSONObject( );
        for( Ruta ruta : aerolinea.getRutas() )
        {
        	//creamos una nueva jRuta
        	JSONObject jRuta = new JSONObject( );
        	//Le agregamos la informacion
        	jRuta.put( HORA_SALIDA, ruta.getHoraLlegada() );
        	jRuta.put( HORA_LLEGADA, ruta.getHoraSalida() );
        	jRuta.put( CODIGO_RUTA, ruta.getCodigoRuta() );
        	
        	//Construir a los aeropuertos
        	Aeropuerto origen = ruta.getOrigen();
        	JSONObject jOrigen = new JSONObject( );
        	jOrigen.put(NOMBRE, origen.getNombre());
        	jOrigen.put(CODIGO, origen.getCodigo());
        	jOrigen.put(NOMBRE_CIUDAD, origen.getNombreCiudad());
        	jOrigen.put(LATITUD, origen.getLatitud());
        	jOrigen.put(LONGITUD, origen.getLongitud());
        	
        	Aeropuerto destino = ruta.getDestino();
        	JSONObject jDestino = new JSONObject();
        	jDestino.put(NOMBRE, destino.getNombre());
        	jDestino.put(CODIGO, destino.getCodigo());
        	jDestino.put(NOMBRE_CIUDAD, destino.getNombreCiudad());
        	jDestino.put(LATITUD, destino.getLatitud());
        	jDestino.put(LONGITUD, destino.getLongitud());
        	
        	//Agregamos a los aeropuertos
        	jRuta.put(ORIGEN, jOrigen);
        	jRuta.put(DESTINO, jDestino);
        
        	jRutas.put( ruta.getCodigoRuta() , jRuta );
        }

        jobject.put( "rutas", jRutas );
    }

//Funcion 7:salvarVuelos
    
    private void salvarVuelos( Aerolinea aerolinea, JSONObject jobject )
    {
        JSONArray jVuelos = new JSONArray( );
        for( Vuelo vuelo : aerolinea.getVuelos() )
        {
        	JSONObject jVuelo = new JSONObject( );
        	jVuelo.put( FECHA, vuelo.getFecha() );
        	jVuelo.put( CODIGO_RUTA, vuelo.getRuta().getCodigoRuta());
        	jVuelo.put( NOMBRE_AVION, vuelo.getAvion().getNombre() );
        	jVuelos.put(jVuelo);
        }

        jobject.put( "vuelos", jVuelos );
    }

//Funcion 8: salvarClientes, ya dada
private void salvarClientes( Aerolinea aerolinea, JSONObject jobject )
    {
        JSONArray jClientes = new JSONArray( );
        for( Cliente cliente : aerolinea.getClientes( ) )
        {
            // Acá también se utilizaron dos estrategias para salvar los clientes.
            // Para los clientes naturales, esta clase extrae la información de los objetos y la organiza para que luego sea salvada.
            // Para los clientes corporativos, la clase ClienteCorporativo hace todo lo que está en sus manos para persistir un cliente
            if( ClienteNatural.NATURAL.equals( cliente.getTipoCliente( ) ) )
            {
                JSONObject jCliente = new JSONObject( );
                jCliente.put( NOMBRE_CLIENTE, cliente.getIdentificador( ) );
                jClientes.put( jCliente );
            }
            else
            {
                ClienteCorporativo cc = ( ClienteCorporativo )cliente;
                JSONObject jCliente = cc.salvarEnJSON( );
                jClientes.put( jCliente );
            }
        }

        jobject.put( "clientes", jClientes );
    }

}
