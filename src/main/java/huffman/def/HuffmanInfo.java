package huffman.def;

public class HuffmanInfo
{
	private int c;                     // caracter o byte
	private int n;                     // cantidad de ocurrencias
	private HuffmanInfo left = null;   // putero al hijo izquierdo
	private HuffmanInfo right = null;  // puntero  al hijo derecho
	
	public HuffmanInfo(){};
	public HuffmanInfo(int c,int n)
	{
		setC(c);
		setN(n);
	}
	
	public int getC()
	{
		return c;
	}
	public void setC(int c)
	{
		this.c=c;
	}
	public int getN()
	{
		return n;
	}
	public void setN(int n)
	{
		this.n=n;
	}
	public HuffmanInfo getLeft()
	{
		return left;
	}
	public void setLeft(HuffmanInfo left)
	{
		this.left=left;
	}
	public HuffmanInfo getRight()
	{
		return right;
	}
	public void setRight(HuffmanInfo right)
	{
		this.right=right;
	}
	
	@Override
	public String toString()
	{
		return (char)c+" ("+n+")";
	}
}
