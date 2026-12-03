package school.sptech.dao;

import school.sptech.config.ConnectionFactory;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.PersistenciaException;
import school.sptech.model.Escuderia;
import school.sptech.model.Piloto;
import school.sptech.model.ResultadoCorrida;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResultadoCorridaDAO {

    private final PilotoDAO pilotoDAO = new PilotoDAO();
    private final EscuderiaDAO escuderiaDAO = new EscuderiaDAO();

    public void cadastrar(
            ResultadoCorrida resultado, Integer idCorrida) {

        resultado.validar();

        String sql = """
                INSERT INTO resultado_corrida (
                    posicao_largada,
                    posicao_chegada,
                    status,
                    fk_piloto,
                    fk_escuderia,
                    fk_corrida
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, resultado, idCorrida);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    resultado.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar resultado", e);
        }
    }

    public ResultadoCorrida buscarPorId(Integer id) {

        String sql = """
                SELECT * FROM resultado_corrida
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultado(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar resultado", e);
        }
    }

    public List<ResultadoCorrida> listar() {

        List<ResultadoCorrida> resultados = new ArrayList<>();

        String sql = """
                SELECT * FROM resultado_corrida
                ORDER BY fk_corrida,
                         posicao_chegada IS NULL,
                         posicao_chegada,
                         posicao_largada
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                resultados.add(mapearResultado(rs));
            }

            return resultados;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar resultados", e);
        }
    }

    public List<ResultadoCorrida> listarPorCorrida(
            Integer idCorrida) {

        List<ResultadoCorrida> resultados = new ArrayList<>();

        String sql = """
                SELECT * FROM resultado_corrida
                WHERE fk_corrida = ?
                ORDER BY posicao_chegada IS NULL,
                         posicao_chegada,
                         posicao_largada
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, idCorrida);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    resultados.add(mapearResultado(rs));
                }
            }

            return resultados;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar resultados da corrida", e);
        }
    }

    public List<ResultadoCorrida> listarPorPiloto(
            Integer idPiloto) {

        List<ResultadoCorrida> resultados = new ArrayList<>();

        String sql = """
                SELECT r.*
                FROM resultado_corrida r
                JOIN corrida c ON r.fk_corrida = c.id
                WHERE r.fk_piloto = ?
                ORDER BY c.data_corrida
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, idPiloto);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    resultados.add(mapearResultado(rs));
                }
            }

            return resultados;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar resultados do piloto", e);
        }
    }

    public void atualizar(
            ResultadoCorrida resultado, Integer idCorrida) {

        resultado.validar();

        String sql = """
                UPDATE resultado_corrida
                SET posicao_largada = ?,
                    posicao_chegada = ?,
                    status = ?,
                    fk_piloto = ?,
                    fk_escuderia = ?,
                    fk_corrida = ?
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            preencherParametros(stmt, resultado, idCorrida);

            stmt.setInt(7, resultado.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao atualizar resultado", e);
        }
    }

    public void excluir(Integer id) {

        String sql = """
                DELETE FROM resultado_corrida
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao excluir resultado", e);
        }
    }

    private void preencherParametros(
            PreparedStatement stmt,
            ResultadoCorrida resultado,
            Integer idCorrida) throws SQLException {

        stmt.setInt(1, resultado.getPosicaoLargada());

        if (resultado.getPosicaoChegada() == null) {
            stmt.setNull(2, Types.INTEGER);
        } else {
            stmt.setInt(2, resultado.getPosicaoChegada());
        }

        stmt.setString(3, resultado.getStatus().name());
        stmt.setInt(4, resultado.getPiloto().getId());
        stmt.setInt(5, resultado.getEscuderia().getId());
        stmt.setInt(6, idCorrida);
    }

    private ResultadoCorrida mapearResultado(ResultSet rs)
            throws SQLException {

        Piloto piloto = pilotoDAO.buscarPorId(
                rs.getInt("fk_piloto")
        );

        Escuderia escuderia = escuderiaDAO.buscarPorId(
                rs.getInt("fk_escuderia")
        );

        ResultadoCorrida resultado = new ResultadoCorrida(
                piloto,
                escuderia,
                rs.getInt("posicao_largada"),
                rs.getObject("posicao_chegada", Integer.class),
                StatusResultado.valueOf(rs.getString("status"))
        );

        resultado.setId(rs.getInt("id"));

        return resultado;
    }
}