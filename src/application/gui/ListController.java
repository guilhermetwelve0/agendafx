package application.gui;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import application.domain.Pessoa;
import application.memory.MemoryPessoas;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

public class ListController implements Initializable{
	
	private Stage stage;
	private Scene scene;
	private Parent root;
	
    // campos da tela
    @FXML
    private TableView<Pessoa> tabelaPessoas;
    @FXML
    private TextField inpFiltro;
    @FXML
    private Button btnNovo;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnExcluir;
    @FXML
    private Label lblTotal;
	
	public void switchToForm(ActionEvent event) {
		try {
			root  = FXMLLoader.load(getClass().getResource("Form.fxml"));
			stage = (Stage)((Node)event.getSource()).getScene().getWindow();
			scene = new Scene(root);
			stage.setScene(scene);
			stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
    private void carregarDados() { 
        ObservableList<Pessoa> pessoaObservableList = FXCollections.observableArrayList(MemoryPessoas.getMemoryPessoa());
        FilteredList<Pessoa> filtrado = new FilteredList<>(pessoaObservableList, p -> true);

        if (inpFiltro != null) {
            inpFiltro.textProperty().addListener((obs, oldVal, newVal) -> {
                String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
                filtrado.setPredicate(p -> {
                    if (filtro.isEmpty()) return true;
                    String nome = p.getNome() == null ? "" : p.getNome().toLowerCase();
                    String sobrenome = p.getSobrenome() == null ? "" : p.getSobrenome().toLowerCase();
                    return nome.contains(filtro) || sobrenome.contains(filtro);
                });
                atualizarTotal(filtrado.size());
            });
        }

        SortedList<Pessoa> ordenado = new SortedList<>(filtrado);
        ordenado.comparatorProperty().bind(this.tabelaPessoas.comparatorProperty());
        this.tabelaPessoas.setItems(ordenado);
        atualizarTotal(ordenado.size());
    }

    private void atualizarTotal(int total) {
        if (lblTotal != null) {
            lblTotal.setText("Total: " + total);
        }
    }

	@Override
	public void initialize(URL location, ResourceBundle resources) {		
		this.tabelaPessoas.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		carregarDados();	
		MemoryPessoas.setIndexPessoaStage(null);
	}
	
	
	// quando clicar em uma linha da tabela retorna o item selecionado
    public void editaPessoa(ActionEvent event) {
        int index = this.tabelaPessoas.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Atenção!");
            alerta.setHeaderText("Selecione um contato");
            alerta.setContentText("Escolha um item da tabela para editar.");
            alerta.show();
            return;
        }
        MemoryPessoas.setIndexPessoaStage(index);
        this.switchToForm(event);
    }

    public void excluirPessoa(ActionEvent event) {
        int index = this.tabelaPessoas.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Atenção!");
            alerta.setHeaderText("Selecione um contato");
            alerta.setContentText("Escolha um item da tabela para excluir.");
            alerta.show();
            return;
        }
        MemoryPessoas.removePessoa(index);
        carregarDados();
    }
	
}
