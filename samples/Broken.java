class Broken{
    int pages;

    public void isLongBook(int p){
        if(p>180){
            System.out.println("It is a long book");
        }
    }
}

class Correct extends Broken{
    public void display(){
        System.out.println("I correct broken class");
    }
}