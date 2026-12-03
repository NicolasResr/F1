package school.sptech.dao;

import school.sptech.config.ConnectionFactory;
import school.sptech.exceptions.PersistenciaException;
import school.sptech.model.Corrida;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CorridaDAO {

    public void cadastrar(Corrida corrida) {

        String sql = """
                INSERT INTO corrida (
                    nome,
                    circuito,
                    data_corrida,
                    quantidade_voltas
                )
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, corrida);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    corrida.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar corrida", e);
        }
    }

    public Corrida buscarPorId(Integer id) {

        String sql = """
                SELECT * FROM corrida
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCorrida(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar corrida", e);
        }
    }

    public List<Corrida> listar() {

        List<Corrida> corridas = new ArrayList<>();

        String sql = """
                SELECT * FROM corrida
                ORDER BY data_corrida
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                corridas.add(mapearCorrida(rs));
            }

            return corridas;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar corridas", e);
        }
    }

    public void atualizar(Corrida corrida) {

        String sql = """
                UPDATE corrida
                SET nome = ?,
                    circuito = ?,
                    data_corrida = ?,
                    quantidade_voltas = ?
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            preencherParametros(stmt, corrida);

            stmt.setInt(5, corrida.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao atualizar corrida", e);
        }
    }

    public void excluir(Integer id) {

        String sql = """
                DELETE FROM corrida
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao excluir corrida", e);
        }
    }

    private void preencherParametros(
            PreparedStatement stmt, Corrida corrida)
            throws SQLException {

        stmt.setString(1, corrida.getNome());
        stmt.setString(2, corrida.getCircuito());
        stmt.setDate(3, Date.valueOf(corrida.getData()));
        stmt.setInt(4, corrida.getQuantidadeVoltas());
    }

    private Corrida mapearCorrida(ResultSet rs)
            throws SQLException {

        Corrida corrida = new Corrida();

        corrida.setId(rs.getInt("id"));
        corrida.setNome(rs.getString("nome"));
        corrida.setCircuito(rs.getString("circuito"));

        corrida.setData(
                rs.getDate("data_corrida").toLocalDate()
        );

        corrida.setQuantidadeVoltas(
                rs.getInt("quantidade_voltas")
        );

        ResultadoCorridaDAO resultadoDAO =
                new ResultadoCorridaDAO();

        corrida.setResultados(
                resultadoDAO.listarPorCorrida(corrida.getId())
        );

        return corrida;
    }
}