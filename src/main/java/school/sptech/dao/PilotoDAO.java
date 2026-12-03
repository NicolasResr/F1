package school.sptech.dao;

import school.sptech.config.ConnectionFactory;
import school.sptech.exceptions.PersistenciaException;
import school.sptech.model.Piloto;
import school.sptech.model.PilotoTitular;
import school.sptech.model.PilotoReserva;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PilotoDAO {

    private static final String SELECT_PILOTOS = """
            SELECT p.*,
                COALESCE(r.vitorias, 0) AS vitorias,
                COALESCE(r.podios, 0) AS podios,
                COALESCE(r.pontos, 0) AS pontos,
                COALESCE(r.participacoes, 0) AS participacoes
            FROM piloto p
            LEFT JOIN (
                SELECT fk_piloto,
                    SUM(CASE
                        WHEN status = 'FINALIZADO'
                        AND posicao_chegada = 1 THEN 1
                        ELSE 0
                    END) AS vitorias,

                    SUM(CASE
                        WHEN status = 'FINALIZADO'
                        AND posicao_chegada BETWEEN 1 AND 3 THEN 1
                        ELSE 0
                    END) AS podios,

                    SUM(CASE
                        WHEN status = 'FINALIZADO' THEN
                            CASE posicao_chegada
                                WHEN 1 THEN 25
                                WHEN 2 THEN 18
                                WHEN 3 THEN 15
                                WHEN 4 THEN 12
                                WHEN 5 THEN 10
                                WHEN 6 THEN 8
                                WHEN 7 THEN 6
                                WHEN 8 THEN 4
                                WHEN 9 THEN 2
                                WHEN 10 THEN 1
                                ELSE 0
                            END
                        ELSE 0
                    END) AS pontos,

                    COUNT(*) AS participacoes

                FROM resultado_corrida
                GROUP BY fk_piloto
            ) r ON r.fk_piloto = p.id
            """;

    public void cadastrar(Piloto piloto) {

        String sql = """
                INSERT INTO piloto (
                    nome,
                    numero,
                    nacionalidade,
                    data_nascimento,
                    salario_base,
                    tipo
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, piloto);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    piloto.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar piloto", e);
        }
    }

    public Piloto buscarPorId(Integer id) {

        String sql = SELECT_PILOTOS + " WHERE p.id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPiloto(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar piloto", e);
        }
    }

    public List<Piloto> listar() {

        List<Piloto> pilotos = new ArrayList<>();

        String sql = SELECT_PILOTOS + " ORDER BY p.id";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pilotos.add(mapearPiloto(rs));
            }

            return pilotos;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar pilotos", e);
        }
    }

    public void atualizar(Piloto piloto) {

        String sql = """
                UPDATE piloto
                SET nome = ?,
                    numero = ?,
                    nacionalidade = ?,
                    data_nascimento = ?,
                    salario_base = ?,
                    tipo = ?
                WHERE id = ?
                AND tipo = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            preencherParametros(stmt, piloto);

            stmt.setInt(7, piloto.getId());
            stmt.setString(8, identificarTipo(piloto));

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao atualizar piloto", e);
        }
    }

    public void excluir(Integer id) {

        String sql = "DELETE FROM piloto WHERE id = ?";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao excluir piloto", e);
        }
    }

    public List<Piloto> listarPorEscuderia(Integer idEscuderia) {

        List<Piloto> pilotos = new ArrayList<>();

        String sql = SELECT_PILOTOS
                + " WHERE p.fk_escuderia = ? ORDER BY p.id";

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, idEscuderia);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pilotos.add(mapearPiloto(rs));
                }
            }

            return pilotos;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar pilotos da escuderia", e);
        }
    }

    public Integer buscarIdEscuderia(Integer idPiloto) {

        String sql = """
                SELECT fk_escuderia
                FROM piloto
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, idPiloto);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getObject(
                            "fk_escuderia", Integer.class);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar escuderia do piloto", e);
        }
    }

    public void vincularEscuderia(
            Integer idPiloto, Integer idEscuderia) {

        String sql = """
                UPDATE piloto
                SET fk_escuderia = ?
                WHERE id = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            if (idEscuderia == null) {
                stmt.setNull(1, Types.INTEGER);
            } else {
                stmt.setInt(1, idEscuderia);
            }

            stmt.setInt(2, idPiloto);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao vincular piloto à escuderia", e);
        }
    }

    private void preencherParametros(
            PreparedStatement stmt, Piloto piloto)
            throws SQLException {

        stmt.setString(1, piloto.getNome());
        stmt.setInt(2, piloto.getNumero());
        stmt.setString(3, piloto.getNacionalidade());
        stmt.setDate(4, Date.valueOf(piloto.getDataNascimento()));
        stmt.setDouble(5, piloto.getSalarioBase());
        stmt.setString(6, identificarTipo(piloto));
    }

    private String identificarTipo(Piloto piloto) {

        if (piloto instanceof PilotoTitular) {
            return "TITULAR";
        }

        if (piloto instanceof PilotoReserva) {
            return "RESERVA";
        }

        throw new IllegalArgumentException(
                "Tipo de piloto desconhecido");
    }

    private Piloto mapearPiloto(ResultSet rs)
            throws SQLException {

        Piloto piloto;

        String tipo = rs.getString("tipo");

        if ("TITULAR".equals(tipo)) {

            PilotoTitular titular = new PilotoTitular();

            titular.setVitorias(rs.getInt("vitorias"));
            titular.setPodios(rs.getInt("podios"));
            titular.setPontos(rs.getInt("pontos"));

            piloto = titular;

        } else if ("RESERVA".equals(tipo)) {

            PilotoReserva reserva = new PilotoReserva();

            reserva.setCorridasDisputadas(
                    rs.getInt("participacoes"));

            piloto = reserva;

        } else {
            throw new SQLException(
                    "Tipo de piloto desconhecido: " + tipo);
        }

        piloto.setId(rs.getInt("id"));
        piloto.setNome(rs.getString("nome"));
        piloto.setNumero(rs.getInt("numero"));
        piloto.setNacionalidade(rs.getString("nacionalidade"));

        piloto.setDataNascimento(
                rs.getDate("data_nascimento").toLocalDate());

        piloto.setSalarioBase(rs.getDouble("salario_base"));

        return piloto;
    }
}