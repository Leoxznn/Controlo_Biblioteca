public class Main {
    public static void main(String[] args) {

        Biblioteca biblioteca = new Biblioteca();

        biblioteca.adicionarLivro(new Livro(1, "Java Concorrente"));
        biblioteca.adicionarLivro(new Livro(2, "Sistemas Operacionais"));

        Runnable usuario = () -> {
            if (biblioteca.emprestarLivro(1)) {
                System.out.println(Thread.currentThread().getName() + " emprestou o livro");
            } else {
                System.out.println(Thread.currentThread().getName() + " não conseguiu emprestar");
            }
        };

        new Thread(usuario, "Usuário 1").start();
        new Thread(usuario, "Usuário 2").start();
    }
}
