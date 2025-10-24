package org.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import io.javalin.rendering.template.JavalinThymeleaf;
import io.javalin.Javalin;
import org.h2.jdbcx.JdbcDataSource;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.example.crud.controller.ProdutoController;
import org.example.crud.dao.ProdutoDAO;

public class Main {

    public static void main(String[] args) throws Exception {
        startApp(7079);
    }

    public static Javalin startApp(int port) {
        try {
            JdbcDataSource dataSource = new JdbcDataSource();
            dataSource.setURL("jdbc:h2:mem:crud_db;DB_CLOSE_DELAY=-1");

            Jdbi jdbi = Jdbi.create(dataSource);
            jdbi.installPlugin(new SqlObjectPlugin());

            String initSql = new String(Files.readAllBytes(Paths.get("src/main/resources/db/init.sql")));
            jdbi.useHandle(handle -> handle.execute(initSql));

            ProdutoDAO produtoDAO = jdbi.onDemand(ProdutoDAO.class);

            ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
            templateResolver.setPrefix("/templates/");
            templateResolver.setSuffix(".html");
            templateResolver.setTemplateMode("HTML");
            templateResolver.setCharacterEncoding("UTF-8");

            TemplateEngine templateEngine = new TemplateEngine();
            templateEngine.setTemplateResolver(templateResolver);
            JavalinThymeleaf javalinThymeleaf = new JavalinThymeleaf(templateEngine);

            Javalin app = Javalin.create(config -> {
                config.fileRenderer(javalinThymeleaf);
                config.staticFiles.add("/public");
            });

            new ProdutoController(produtoDAO);

            app.get("/", ProdutoController::listarProdutos);
            app.get("/novo", ProdutoController::exibirFormularioCadastro);
            app.get("/editar/{id}", ProdutoController::exibirFormularioEdicao);
            app.post("/salvar", ProdutoController::salvarProduto);
            app.post("/deletar/{id}", ProdutoController::deletarProduto);

            app.start(port);
            return app;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao iniciar o servidor Javalin", e);
        }
    }
}
