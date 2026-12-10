package com.industria.sistema_almoxarifado.config;

import com.industria.sistema_almoxarifado.model.Fornecedor;
import com.industria.sistema_almoxarifado.model.Insumo;
import com.industria.sistema_almoxarifado.model.Setor;
import com.industria.sistema_almoxarifado.model.Usuario;
import com.industria.sistema_almoxarifado.repository.FornecedorRepository;
import com.industria.sistema_almoxarifado.repository.InsumoRepository;
import com.industria.sistema_almoxarifado.repository.SetorRepository;
import com.industria.sistema_almoxarifado.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final SetorRepository setorRepository;
    private final FornecedorRepository fornecedorRepository;
    private final InsumoRepository insumoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            SetorRepository setorRepository,
            FornecedorRepository fornecedorRepository,
            InsumoRepository insumoRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.setorRepository = setorRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.insumoRepository = insumoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setNome("Gabriel");
            admin.setLogin("gabriel");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setAtivo(true);
            usuarioRepository.save(admin);
        }

        if (setorRepository.count() == 0 && fornecedorRepository.count() == 0 && insumoRepository.count() == 0) {
            // 1. Setores (IDs 1 e 2)
            Setor envase = new Setor();
            envase.setNome("Envase");
            envase.setDescricao("Linha de envase e rotulagem");
            envase.setAtivo(true);

            Setor xaroparia = new Setor();
            xaroparia.setNome("Xaroparia");
            xaroparia.setDescricao("Preparo de xarope simples e composto");
            xaroparia.setAtivo(true);

            setorRepository.saveAll(List.of(envase, xaroparia));

            // 2. Fornecedores (IDs 1 e 2)
            Fornecedor fornEmbalagens = new Fornecedor();
            fornEmbalagens.setNome("Ambev Embalagens Ltda");
            fornEmbalagens.setCnpj("12345678000199");
            fornEmbalagens.setTelefone("71999990001");
            fornEmbalagens.setAtivo(true);

            Fornecedor fornAcucar = new Fornecedor();
            fornAcucar.setNome("Usina Açúcar Brasil S/A");
            fornAcucar.setCnpj("98765432000110");
            fornAcucar.setTelefone("71988887777");
            fornAcucar.setAtivo(true);

            fornecedorRepository.saveAll(List.of(fornEmbalagens, fornAcucar));

            // 3. Insumos (IDs 1, 2 e 3)
            Insumo garrafa = new Insumo();
            garrafa.setNome("Garrafa PET 2L");
            garrafa.setUnidadeMedida("UN");
            garrafa.setQuantidadeAtual(new BigDecimal("200"));
            garrafa.setEstoqueMinimo(new BigDecimal("50"));
            garrafa.setFornecedor(fornEmbalagens);
            garrafa.setAtivo(true);

            Insumo acucar = new Insumo();
            acucar.setNome("Açúcar Cristal");
            acucar.setUnidadeMedida("KG");
            acucar.setQuantidadeAtual(new BigDecimal("30.000"));
            acucar.setEstoqueMinimo(new BigDecimal("50.000"));
            acucar.setFornecedor(fornAcucar);
            acucar.setAtivo(true);

            Insumo essencia = new Insumo();
            essencia.setNome("Essência de Guaraná");
            essencia.setUnidadeMedida("L");
            essencia.setQuantidadeAtual(new BigDecimal("100.000"));
            essencia.setEstoqueMinimo(new BigDecimal("20.000"));
            essencia.setFornecedor(fornAcucar);
            essencia.setAtivo(true);

            insumoRepository.saveAll(List.of(garrafa, acucar, essencia));
        }
    }
}