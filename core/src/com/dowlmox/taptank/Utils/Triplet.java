package com.dowlmox.taptank.Utils;

/**
 * Created by wormer on 03.04.2016.
 */
public class Triplet<T, U, V>
{
	T a;
	U b;
	V c;

	public Triplet(T a, U b, V c)
	{
		this.a = a;
		this.b = b;
		this.c = c;
	}

	public T getA(){ return a;}
	public U getB(){ return b;}
	public V getC(){ return c;}
}