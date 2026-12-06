Create Table Usuario (
	email VARCHAR(50) NOT NULL,
	nome VARCHAR(100),
	genero VARCHAR(30),
	idade int
	CHECK(idade between 12 and 100),
	PRIMARY KEY (email)
);

Create Table Jogatina(
	jogo VARCHAR(100) NOT NULL,
	email_usuario VARCHAR(50) NOT NULL,
	data_jogada date NOT NULL,
	PRIMARY KEY (jogo, email_usuario),
	FOREIGN KEY (email_usuario)
	REFERENCES Usuario(email)
);

Create Table Avaliacao(
	codigo_avaliacao int GENERATED ALWAYS AS IDENTITY,
	jogo_avaliado VARCHAR(100) NOT NULL,
	data_avaliacao date NOT NULL,
	descricao VARCHAR(100),
	PRIMARY KEY (codigo_avaliacao),
	UNIQUE (jogo_avaliado, data_avaliacao)
);

Create Table Questao(
	enunciado VARCHAR(150) PRIMARY KEY,
	tipo VARCHAR(6) NOT NULL CHECK(tipo in ('escala', 'livre'))
);

Create Table Convocados_a_Avaliar(
	email_avaliador VARCHAR(50) NOT NULL,
	codigo_avaliacao int NOT NULL,
	anonimato BOOLEAN DEFAULT false,
	PRIMARY KEY (email_avaliador, codigo_avaliacao),
	FOREIGN KEY (email_avaliador) REFERENCES Usuario(email),
	FOREIGN KEY (codigo_avaliacao) REFERENCES Avaliacao(codigo_avaliacao)
);

Create Table Questao_em_Avaliacao(
	enunciado_questao VARCHAR(150) NOT NULL,
	codigo_avaliacao int NOT NULL,
	PRIMARY KEY (enunciado_questao, codigo_avaliacao),
	FOREIGN KEY (enunciado_questao) REFERENCES Questao(enunciado),
	FOREIGN KEY (codigo_avaliacao) REFERENCES Avaliacao(codigo_avaliacao)
);

Create Table Resposta_Escala(
	email_avaliador VARCHAR(50) NOT NULL,
	codigo_avaliacao int NOT NULL,
	questao_enunciada VARCHAR(150) NOT NULL,
	nota int NOT NULL CHECK (nota BETWEEN 1 and 5),
	PRIMARY KEY(email_avaliador, codigo_avaliacao, questao_enunciada),
	FOREIGN KEY (email_avaliador) REFERENCES Usuario(email),
	FOREIGN KEY (codigo_avaliacao) REFERENCES Avaliacao(codigo_avaliacao),
	FOREIGN KEY (questao_enunciada) REFERENCES Questao(enunciado)
);

Create Table Resposta_livre(
	email_avaliador VARCHAR(50) NOT NULL,
	codigo_avaliacao int NOT NULL,
	questao_enunciada VARCHAR(150) NOT NULL,
	texto VARCHAR(350) NOT NULL CHECK (TRIM(texto) <> ''),
	PRIMARY KEY(email_avaliador, codigo_avaliacao, questao_enunciada),
	FOREIGN KEY (email_avaliador) REFERENCES Usuario(email),
	FOREIGN KEY (codigo_avaliacao) REFERENCES Avaliacao(codigo_avaliacao),
	FOREIGN KEY (questao_enunciada) REFERENCES Questao(enunciado)
);