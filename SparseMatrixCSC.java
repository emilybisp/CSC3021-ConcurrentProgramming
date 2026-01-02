package uk.ac.qub.csc3021.graph;

import java.io.File;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.FileInputStream;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;

// This class represents the adjacency matrix of a graph as a sparse matrix
// in compressed sparse columns format (CSC). The incoming edges for each
// vertex are listed.
public class SparseMatrixCSC extends SparseMatrix {
    // variable declarations
    // ...
    int num_vertices; // Number of vertices in the graph
    int num_edges;    // Number of edges in the graph
	int[] row_indices;
	int[] col_pointers;

    public SparseMatrixCSC( String file ) {
	try {
	    InputStreamReader is
		= new InputStreamReader( new FileInputStream( file ), "UTF-8" );
	    BufferedReader rd = new BufferedReader( is );
	    readFile( rd );
	} catch( FileNotFoundException e ) {
	    System.err.println( "File not found: " + e );
	    return;
	} catch( UnsupportedEncodingException e ) {
	    System.err.println( "Unsupported encoding exception: " + e );
	    return;
	} catch( Exception e ) {
	    System.err.println( "Exception: " + e );
	    return;
	}
    }

    int getNext( BufferedReader rd ) throws Exception {
	String line = rd.readLine();
	if( line == null )
	    throw new Exception( "premature end of file" );
	return Integer.parseInt( line );
    }

    void readFile( BufferedReader rd ) throws Exception {
	String line = rd.readLine();
	if( line == null )
	    throw new Exception( "premature end of file" );
	if( !line.equalsIgnoreCase( "CSC" ) && !line.equalsIgnoreCase( "CSC-CSR" ) )
	    throw new Exception( "file format error -- header" );
	
	num_vertices = getNext(rd);
	num_edges = getNext(rd);

	// allocate data structure
	row_indices = new int[num_edges];
	col_pointers = new int[num_vertices + 1];

	int[] edgeCount = new int[num_vertices];
	//for (int i = 0; i <= num_vertices; i++) {
	//	col_pointers[i] = 0;
	//}

	for( int i=0; i < num_vertices; ++i ) {
		line = rd.readLine();
		if( line == null )
			throw new Exception( "premature end of file" );
		String elm[] = line.split( " " );
		assert Integer.parseInt( elm[0] ) == i : "Error in CSC file";
		for( int j=1; j < elm.length; ++j ) {
			int src = Integer.parseInt( elm[j] );
			// TODO:
			//    Record an edge from source src to destination i
			// ...
			edgeCount[i]++;
		}
	}
	col_pointers[0]=0;
	for(int i=1; i < num_vertices; i++) {
		col_pointers[i] = col_pointers[i-1] + edgeCount[i-1];
	}
	int[] tempIndex = new int[num_vertices];
	for(int i=0; i < num_vertices; i++) {
		tempIndex[i] = col_pointers[i];
	}
	rd = new BufferedReader(new InputStreamReader(new FileInputStream("file")));
	rd.readLine();
	rd.readLine();

	for(int i=0; i < num_vertices; i++) {
		line = rd.readLine();
		String elm[] = line.split(" ");
		for(int j=1; j < elm.length; j++) {
			int src = Integer.parseInt(elm[j]);
			row_indices[tempIndex[i]++] = src;
		}
	}
    }

    // Return number of vertices in the graph
    public int getNumVertices() { return num_vertices; }

    // Return number of edges in the graph
    public int getNumEdges() { return num_edges; }


    // Auxiliary function for PageRank calculation
    public void calculateOutDegree( int outdeg[] ) {

	//    Calculate the out-degree for every vertex, i.e., the
	//    number of edges where a vertex appears as a source vertex.
	// ...
		for (int i = 0; i < num_edges; i++) {
			outdeg[i] = 0;
		}

		for (int i = 0; i < num_edges; i++) {
			outdeg[row_indices[i]]++;
		}
    }
    
    public void edgemap( Relax relax ) {

	//    Iterate over all edges in the sparse matrix and call "relax"
	//    on each edge.
	// ...
		int j;
		for (int i = 0; i < num_vertices; i++) {
			for (j = col_pointers[i]; j < col_pointers[i + 1]; j++) {
				int source = row_indices[j];
				relax.relax(source, i);  // Apply the relax operation (PageRank logic)
			}
		}
    }

    public void ranged_edgemap( Relax relax, int from, int to ) {
	// Only implement for parallel/concurrent processing
	// if you find it useful. Not relevant for the first assignment.

	//    Iterate over partition indicated by from...to and calculate
	//    the contribution to the new PageRank value of a destination
	//    vertex made by the corresponding source vertex

    }
}

