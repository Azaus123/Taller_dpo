package uniandes.dpoo.aerolinea.consola;

import java.io.IOException;
import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.persistencia.CentralPersistencia;
import uniandes.dpoo.aerolinea.persistencia.PersistenciaAerolineaJson;
import uniandes.dpoo.aerolinea.persistencia.TipoInvalidoException;

public class ConsolaArerolinea extends ConsolaBasica
{
    private Aerolinea unaAerolinea;

    /**
     * Es un método que corre la aplicación y realmente no hace nada interesante: sólo muestra cómo se podría utilizar la clase Aerolínea para hacer pruebas.
     */
    public void correrAplicacion( )
    {
        try
        {
            unaAerolinea = new Aerolinea( );
            //String archivo = this.pedirCadenaAlUsuario( "Digite el nombre del archivo json con la información de una aerolinea" );
            unaAerolinea.cargarAerolinea( "./datos/" + "aerolinea.json", CentralPersistencia.JSON);
            unaAerolinea.cargarTiquetes( "./datos/" + "tiquetes.json", CentralPersistencia.JSON );
            //Utilizarla: esto crea un nuevo archivo llamado nueva_aero con la info cargada
            PersistenciaAerolineaJson persistencia = new PersistenciaAerolineaJson();
            persistencia.salvarAerolinea("./datos/" + "nueva_aero.json", unaAerolinea);
            
            
        }
        catch( TipoInvalidoException e )
        {
            e.printStackTrace( );
        }
        catch( IOException e )
        {
            e.printStackTrace();
        }
        catch( InformacionInconsistenteException e )
        {
            e.printStackTrace();
        }
    }

    public static void main( String[] args )
    {
        ConsolaArerolinea ca = new ConsolaArerolinea( );
        ca.correrAplicacion( );
    }

	
}
