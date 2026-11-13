class Car{
    Engine engine;
    List<Engine> list;
    Map<String,List<Fuel>> map;
    int x=Fuel.LIMIT;

    Car(Fuel f)throws Engine{
    }

    public void petrol(Fuel f){
    }

    public Engine getEngine() {
        return engine;
    }

    public void fuel(){
        Fuel diesel=new Fuel();
        Engine.check();
        engine.start();
        System.out.println(x);
        run(Fuel);
    }

    public Engine get() throws Engine{
    }
}