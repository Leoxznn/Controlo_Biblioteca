import java.util.*;
import java.util.concurrent.locks.*;

public class Biblioteca {

    private final Map<Integer, Livro> livros = new HashMap<>();
    private final Map<Integer, Usuario> usuarios = new HashMap<>();

    // Cadastro de livros
    private final ReentrantLock livroLock = new ReentrantLock();

    // Empréstimos
    private final ReadWriteLock emprestimoLock = new ReentrantReadWriteLock();

    // Consulta de disponibilidade
    private final StampedLock consultaLock = new StampedLock();

    // Gerenciamento de usuários
    private final Lock usuarioLock = new ReentrantLock();
    private final Condition usuarioCondition = usuarioLock.newCondition();

    public void adicionarLivro(Livro livro) {
        livroLock.lock();
        try {
            livros.put(livro.getId(), livro);
        } finally {
            livroLock.unlock();
        }
    }

    public boolean emprestarLivro(int livroId) {
        emprestimoLock.writeLock().lock();
        try {
            Livro livro = livros.get(livroId);
            if (livro != null && livro.isDisponivel()) {
                livro.emprestar();
                return true;
            }
            return false;
        } finally {
            emprestimoLock.writeLock().unlock();
        }
    }

    public void devolverLivro(int livroId) {
        emprestimoLock.writeLock().lock();
        try {
            Livro livro = livros.get(livroId);
            if (livro != null) {
                livro.devolver();
            }
        } finally {
            emprestimoLock.writeLock().unlock();
        }

        usuarioLock.lock();
        try {
            usuarioCondition.signalAll(); // notifica usuários esperando
        } finally {
            usuarioLock.unlock();
        }
    }

    public boolean consultarDisponibilidade(int livroId) {
        long stamp = consultaLock.tryOptimisticRead();
        Livro livro = livros.get(livroId);
        boolean disponivel = livro != null && livro.isDisponivel();

        if (!consultaLock.validate(stamp)) {
            stamp = consultaLock.readLock();
            try {
                livro = livros.get(livroId);
                disponivel = livro != null && livro.isDisponivel();
            } finally {
                consultaLock.unlockRead(stamp);
            }
        }
        return disponivel;
    }

    public void adicionarUsuario(Usuario usuario) {
        usuarioLock.lock();
        try {
            usuarios.put(usuario.getId(), usuario);
            usuarioCondition.signal();
        } finally {
            usuarioLock.unlock();
        }
    }
}
