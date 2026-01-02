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
// in compressed sparse rows format (CSR), where a row index corresponds to
// a source vertex and a column index corresponds to a destination
public class SparseMatrixCSR extends SparseMatrix {
    // variable declarations
    // ...
    int num_vertices; // Number of vertices in the graph
    int num_edges;    // Number of edges in the graph
	int[] col_indices;
	int[] row_pointers;

    public SparseMatrixCSR( String file ) {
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
	if( !line.equalsIgnoreCase( "CSR" ) && !line.equalsIgnoreCase( "CSC-CSR" ) )
	    throw new Exception( "file format error -- header" );
	
	num_vertices = getNext(rd);
	num_edges = getNext(rd);

	// Allocate memory for the CSR representation
	// ...
	col_indices = new int[num_edges];
	row_pointers = new int[num_vertices + 1];

	int[] edgeCount = new int[num_vertices];

	for( int i=0; i < num_vertices; ++i ) {
		line = rd.readLine();
		if( line == null )
			throw new Exception( "premature end of file" );
		String elm[] = line.split( " " );
		assert Integer.parseInt( elm[0] ) == i : "Error in CSR file";
		for( int j=1; j < elm.length; ++j ) {
			int dst = Integer.parseInt( elm[j] );
			// TODO:
			//    Record an edge from source i to destination dst
			// ...
			edgeCount[i]++;
		}
	}
	row_pointers[0]=0;
	for(int i=1; i < num_vertices; i++) {
		row_pointers[i] = row_pointers[i-1] + edgeCount[i-1];
	}

	int[] tempIndex = new int[num_vertices];
	for(int i=0; i < num_vertices; i++) {
		tempIndex[i] = row_pointers[i];
	}

	rd = new BufferedReader(new InputStreamReader(new FileInputStream("file")));
	rd.readLine();
	rd.readLine();

	for(int i=0; i < num_vertices; i++) {
		line = rd.readLine();
		String elm[] = line.split(" ");
		for(int j=1; j < elm.length; j++) {
			int dst = Integer.parseInt(elm[j]);
			col_indices[tempIndex[i]++] = dst;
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
		for(int i=0; i < num_vertices; i++) {
			outdeg[i] = 0;
		}
		for(int i=0; i < num_edges; i++) {
			for(int j=0; i<num_vertices; j++){
				if(row_pointers[j] <= i && i < row_pointers[j+1]){
					outdeg[j]++;
				}
			}
		}
    }
    
    // Apply relax once to every edge in the graph
    public void edgemap( Relax relax ) {

	//    Iterate over all edges in the sparse matrix and calculate
	//    the contribution to the new PageRank value of a destination
	//    vertex made by the corresponding source vertex
	// ...
		for(int i=0; i < num_vertices; i++) {
			for(int j = row_pointers[i]; j < row_pointers[i+1]; j++) {
				int dst = col_indices[j];
				relax.relax(i,dst);
			}
		}
    }

    public void ranged_edgemap( Relax relax, int from, int to ) {
	// Only implement for parallel/concurrent processing
	// if you find it useful. Not relevant for the first assignment.
    }
}

