package gui;

public class HiloRefresco extends Thread {
	
	private static final int SEGUNDOS = 5; //tiempo entre una vuelta y la siguiente

	private Runnable tarea; //lo que se hace en cada vuelta

	public HiloRefresco(Runnable tarea) {
		this.tarea = tarea;
	}

	//run() es lo que ejecuta el hilo después de llamar a start()
	@Override
	public void run() {
		//Se repite hasta que alguien llame a interrupt()
		while (!isInterrupted()) {
			try {
				Thread.sleep(SEGUNDOS * 1000); //sleep va en milisegundos
			} catch (InterruptedException e) {
				//Si se interrumpe mientras duerme, el hilo termina
				return;
			}
			tarea.run();
		}
	}
}
