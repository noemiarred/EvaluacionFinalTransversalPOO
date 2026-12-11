package cl.duoc.petstyle.dao;

import cl.duoc.petstyle.conexion.ConexionBD;
import cl.duoc.petstyle.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicioJDBCDao implements ServicioDAO{

    @Override
    public List<Servicio> obtenerTodos() throws PersistenciaException {
        List<Servicio> servicios = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection()){
            List<Dueno> duenos = cargarDuenos(conexion);
            List<OpcionComboBox> estados = cargarComboBox(conexion, "SELECT id_estado, nombre FROM estado");
            List<OpcionComboBox> tiposCorte = cargarComboBox(conexion, "SELECT id_tipo_corte, nombre FROM tipo_corte");

            String sql = "SELECT * FROM servicio ORDER BY codigo";
            try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){

                while ( rs.next()){
                    String codigo = rs.getString("codigo");
                    String nombreMascota = rs.getString("nombre_mascota");
                    String raza = rs.getString("raza");
                    double peso = rs.getDouble("peso");
                    int edad = rs.getInt("edad");
                    LocalDate fechaReserva = rs.getDate("fecha_reserva").toLocalDate();
                    String horaReserva = rs.getString("hora_reserva");

                    String rutDueno = rs.getString("rut_dueno");

                    int idEstado = rs.getInt("id_estado");
                    String estado = buscarNombre(estados, idEstado);
                    Dueno dueno = buscarDueno(duenos, rutDueno);

                    int idTipoServicio = rs.getInt("id_tipo_servicio");

                    Servicio servicio;

                    if (idTipoServicio == 1) {
                        boolean conPulgas = rs.getBoolean("con_pulgas");
                        boolean limpiezaDental = rs.getBoolean("limpieza_dental");
                        servicio = new Bano(codigo, nombreMascota, raza,peso,edad,fechaReserva,horaReserva, dueno, conPulgas, limpiezaDental);
                    } else {
                        int idTipoCorte = rs.getInt("id_tipo_corte");
                        String tipoCorte = buscarNombre(tiposCorte,idTipoCorte);
                        boolean conNudos = rs.getBoolean("con_nudos");

                        servicio = new CortePelo(codigo,nombreMascota,raza,peso,edad,fechaReserva,horaReserva,dueno,tipoCorte,conNudos);
                    }

                    servicio.setEstado(estado);
                    servicios.add(servicio);
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar las reservas.", e);
        }
        return servicios;
    }

    @Override
    public void insertar(Servicio servicio) throws PersistenciaException {
        int idTipoServicio;
        String tipoServicio = servicio.getTipo();
        String sql;
        if (tipoServicio.equals(Bano.TIPO)) {
            sql = "INSERT INTO servicio (codigo, id_tipo_servicio, rut_dueno, nombre_mascota, raza, peso, edad, fecha_reserva, hora_reserva, con_pulgas, limpieza_dental) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            idTipoServicio = 1;
        } else {
            sql = "INSERT INTO servicio (codigo, id_tipo_servicio, rut_dueno, nombre_mascota, raza, peso, edad, fecha_reserva, hora_reserva, id_tipo_corte, con_nudos) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            idTipoServicio = 2;
        }


        try(Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try{
                validarCupo(conexion,idTipoServicio,tipoServicio);


                try (PreparedStatement ps = conexion.prepareStatement(sql)){
                    ps.setString(1,servicio.getCodigo());
                    ps.setInt(2,idTipoServicio);
                    ps.setString(3,servicio.getDueno().getRut());
                    ps.setString(4,servicio.getNombreMascota());
                    ps.setString(5,servicio.getRaza());
                    ps.setDouble(6,servicio.getPeso());
                    ps.setInt(7,servicio.getEdad());
                    ps.setDate(8,java.sql.Date.valueOf(servicio.getFechaReserva()));
                    ps.setString(9,servicio.getHoraReserva());

                    if (servicio instanceof Bano) {
                        Bano bano = (Bano) servicio;

                        ps.setBoolean(10,bano.isConPulgas());
                        ps.setBoolean(11,bano.isLimpiezaDental());
                    } else {
                        CortePelo cortePelo = (CortePelo) servicio;
                        int idTipoCorte = buscarIdTipoCorte(conexion, cortePelo.getTipoCorte());

                        ps.setInt(10, idTipoCorte);
                        ps.setBoolean(11, cortePelo.isConNudos());
                    }

                    int filasAfectadas = ps.executeUpdate();
                    if (filasAfectadas != 1) {
                        throw new SQLException("Ocurrió un error, no se pudo crear la reserva.");
                    }

                }
                conexion.commit();
            }catch (SQLException | PersistenciaException e) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRevertir){
                    e.addSuppressed(errorRevertir);
                }

                throw e;
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una reserva con ese código.", e);
            }

            throw new PersistenciaException("No se pudo registrar la reserva.",e);
        }

    }

    @Override
    public void actualizar(Servicio servicio) throws PersistenciaException {
        String tipoServicio = servicio.getTipo();
        String sql;
        if (tipoServicio.equals("Baño")) {
            sql = "UPDATE servicio SET rut_dueno=?, nombre_mascota=?, raza=?, peso=?, edad=?, fecha_reserva=?, hora_reserva=?, con_pulgas=?, limpieza_dental=?, id_tipo_corte=null, con_nudos=null WHERE codigo = ?";
        } else {
            sql = "UPDATE servicio SET rut_dueno=?, nombre_mascota=?, raza=?, peso=?, edad=?, fecha_reserva=?, hora_reserva=?, con_pulgas=null, limpieza_dental=null, id_tipo_corte=?, con_nudos=? WHERE codigo = ?";
        }

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1,servicio.getDueno().getRut());
            ps.setString(2,servicio.getNombreMascota());
            ps.setString(3,servicio.getRaza());
            ps.setDouble(4,servicio.getPeso());
            ps.setInt(5,servicio.getEdad());
            ps.setDate(6,java.sql.Date.valueOf(servicio.getFechaReserva()));
            ps.setString(7,servicio.getHoraReserva());

            if (servicio instanceof Bano) {
                Bano bano = (Bano) servicio;

                ps.setBoolean(8,bano.isConPulgas());
                ps.setBoolean(9,bano.isLimpiezaDental());
            } else {
                CortePelo cortePelo = (CortePelo) servicio;
                int idTipoCorte = buscarIdTipoCorte(conexion, cortePelo.getTipoCorte());

                ps.setInt(8, idTipoCorte);
                ps.setBoolean(9, cortePelo.isConNudos());
            }

            ps.setString(10, servicio.getCodigo());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new SQLException("Ocurrió un error, no se pudo editar la reserva.");
            }


        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo editar la reserva.",e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM servicio WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1,codigo);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new PersistenciaException("No se encontró una reserva con el código " + codigo, null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la reserva.",e);
        }
    }

    @Override
    public void cambiarEstado(Servicio servicio) throws PersistenciaException {
        String estadoActual = servicio.getEstado();
        int idEstadoActual;
        int idEstadoSiguiente;

        if (Estado.RESERVADO.equals(estadoActual)) {
            idEstadoActual = 1;
            idEstadoSiguiente = 2;
        } else if (Estado.EN_PROCESO.equals(estadoActual)){
            idEstadoActual = 2;
            idEstadoSiguiente = 3;
        }else if (Estado.LISTO_PARA_ENTREGA.equals(estadoActual)){
            idEstadoActual = 3;
            idEstadoSiguiente = 4;
        } else {
            throw new PersistenciaException("La atención ya está finalizada.", null);
        }

        String sql = "UPDATE servicio SET id_estado = ? WHERE codigo = ? AND id_estado = ?";

        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setInt(1,idEstadoSiguiente);
            ps.setString(2,servicio.getCodigo());
            ps.setInt(3,idEstadoActual);

            int filasAfectadas = ps.executeUpdate();

            if(filasAfectadas != 1) {
                throw new PersistenciaException("La reserva cambió de estado o ya no existe. Vuelve a cargar el listado.", null);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado de la reserva",e);
        }
    }

    @Override
    public List<Dueno> obtenerDuenos() throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection()){
            return cargarDuenos(conexion);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los dueños.", e);
        }
    }

    private void validarCupo(Connection conexion, int idTipoServicio, String tipo) throws SQLException, PersistenciaException {
        String sqlBloqueo = "SELECT id_tipo_servicio FROM tipo_servicio WHERE id_tipo_servicio = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sqlBloqueo)){
            ps.setInt(1, idTipoServicio);

            try (ResultSet rs = ps.executeQuery()){
                if (!rs.next()){
                    throw new SQLException("No se encontró el tipo de servicio");
                }
            }

        }

        String sqlCupo = "SELECT COUNT(*) FROM servicio WHERE id_tipo_servicio = ? AND id_estado <> ?";

        try (PreparedStatement ps = conexion.prepareStatement(sqlCupo)){
            ps.setInt(1,idTipoServicio);
            ps.setInt(2,4);

            try (ResultSet rs = ps.executeQuery()){
                rs.next();
                int pendientes = rs.getInt(1);

                if (pendientes >= 2){
                    throw new PersistenciaException("Ya hay 2 servicios de "+tipo+" pendientes de entrega.", null);
                }
            }
        }

    }

    private List<Dueno> cargarDuenos(Connection conexion) throws SQLException {
        List<Dueno> duenos = new ArrayList<>();
        String sql = "SELECT * FROM dueno";

        try (PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            while (rs.next()){

                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre_completo");
                int telefono = rs.getInt("telefono");
                Integer segundoTelefono =rs.getInt("segundo_telefono");
                if (rs.wasNull()) {
                    segundoTelefono = null;
                }

                Dueno nuevoDueno = new Dueno(rut, nombre, telefono,segundoTelefono);

                duenos.add(nuevoDueno);
            }

        }
        return duenos;
    }

    private Dueno buscarDueno(List<Dueno> duenos, String rut) throws SQLException{
        for (Dueno dueno : duenos) {
            if (dueno.getRut().equals(rut)){
                return dueno;
            }
        }
        throw new SQLException("No se encontró el dueño con RUT " + rut);
    }

    private List<OpcionComboBox> cargarComboBox(Connection conexion, String sql) throws SQLException {
        List<OpcionComboBox> opciones = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                int id = rs.getInt(1);
                String nombre = rs.getString(2);
                opciones.add(new OpcionComboBox(id,nombre));
            }
        }
        return opciones;
    }

    private String buscarNombre(List<OpcionComboBox> opciones, int id) throws SQLException{
        for (OpcionComboBox opcion : opciones) {
            if (opcion.id == id) {
                return opcion.nombre;
            }
        }

        throw new SQLException("No se encontró la opción de catálogo con ID " + id);
    }

    private int buscarIdTipoCorte(Connection conexion, String nombre) throws SQLException {
        String sql = "SELECT id_tipo_corte FROM tipo_corte WHERE nombre = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return rs.getInt("id_tipo_corte");
                }
            }
        }

        throw new SQLException("No se encontró el tipo de corte: " +nombre);
    }

    private static class OpcionComboBox {
        private int id;
        private String nombre;

        public OpcionComboBox(int id, String nombre){
            this.id = id;
            this.nombre = nombre;
        }
    }
}
