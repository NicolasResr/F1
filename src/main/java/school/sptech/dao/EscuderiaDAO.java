package school.sptech.dao;

import school.sptech.config.ConnectionFactory;
import school.sptech.exceptions.PersistenciaException;
import school.sptech.model.Escuderia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EscuderiaDAO {

    public void cadastrar(Escuderia escuderia) {

        String sql = """
                INSERT INTO escuderia (nome, pais, orcamento)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, escuderia.getNome());
            stmt.setString(2, escuderia.getPais());
            stmt.setDouble(3, escuderia.getOrcamento());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    escuderia.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar escuderia", e);
        }
    }

    public Escuderia buscarPorId(Integer id) {

        String sql = """
                SELECT * FROM escuderia
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapearEscuderia(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar escuderia", e);
        }
    }

    public List<Escuderia> listar() {

        List<Escuderia> escuderias = new ArrayList<>();

        String sql = "SELECT * FROM escuderia ORDER BY id";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                escuderias.add(mapearEscuderia(rs));
            }

            return escuderias;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar escuderias", e);
        }
    }

    public void atualizar(Escuderia escuderia) {

        String sql = """
                UPDATE escuderia
                SET nome = ?, pais = ?, orcamento = ?
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, escuderia.getNome());
            stmt.setString(2, escuderia.getPais());
            stmt.setDouble(3, escuderia.getOrcamento());
            stmt.setInt(4, escuderia.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao atualizar escuderia", e);
        }
    }

    public void excluir(Integer id) {

        String sql = """
                DELETE FROM escuderia
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao excluir escuderia", e);
        }
    }

    private Escuderia mapearEscuderia(ResultSet rs)
            throws SQLException {

        Escuderia escuderia = new Escuderia();

        escuderia.setId(rs.getInt("id"));
        escuderia.setNome(rs.getString("nome"));
        escuderia.setPais(rs.getString("pais"));
        escuderia.setOrcamento(rs.getDouble("orcamento"));

        PilotoDAO pilotoDAO = new PilotoDAO();

        escuderia.setPilotos(
                pilotoDAO.listarPorEscuderia(escuderia.getId())
        );

        return escuderia;
    }
}